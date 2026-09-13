package umonaz.omnibus.postit.usecase;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import umonaz.omnibus.notification.service.DoorActivityNotifier;
import umonaz.omnibus.postit.domain.command.PostItCommand;
import umonaz.omnibus.postit.domain.model.entity.PostIt;
import umonaz.omnibus.postit.exception.AttachOwnDoorForBiddenException;
import umonaz.omnibus.postit.exception.AttachTargetDoorNotFoundException;
import umonaz.omnibus.postit.exception.PostItBlockedException;
import umonaz.omnibus.postit.port.in.RegisterPostItService;
import umonaz.omnibus.postit.port.out.PostItSaver;
import umonaz.omnibus.postit.quota.PostItAttachQuota;
import umonaz.omnibus.postit.validator.OwnerOnlyVisibilityValidator;
import umonaz.omnibus.service.annotation.UseCase;
import umonaz.omnibus.userblock.repository.UserBlockRepository;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.port.out.UserLoader;

@UseCase
@RequiredArgsConstructor
public class RegisterPostItUseCase implements RegisterPostItService {

    private final PostItSaver postitSaver;
    private final UserLoader userLoader;
    private final PostItAttachQuota postItAttachQuota;
    private final OwnerOnlyVisibilityValidator ownerOnlyVisibilityValidator;
    private final UserBlockRepository userBlockRepository;
    private final DoorActivityNotifier doorActivityNotifier;

    @Override
    @Transactional
    public PostIt register(UUID authorUserId, UUID ownerUserId, PostItCommand postitCommand) {

        List<UUID> ids = List.of(authorUserId, ownerUserId);
        List<Users> users = userLoader.loadByIds(ids);

        Map<UUID, Users> map = users.stream().collect(Collectors.toMap(Users::getId, Function.identity()));

        if (map.size() != 2) {
            throw new AttachOwnDoorForBiddenException();
        }

        Users authorUser = map.get(authorUserId);
        Users ownerUser = map.get(ownerUserId);

        if (Objects.isNull(ownerUser.getDoor())) {
            throw new AttachTargetDoorNotFoundException();
        }

        verifyNotBlocked(authorUserId, ownerUserId);

        // 한도(쓸 수 있는가)를 공개 범위(어떻게 쓸 수 있는가)보다 먼저 본다. 둘 다 이 트랜잭션에서 차감하므로
        // 뒤의 검증이 막히면 앞에서 쓴 무료·크레딧도 함께 되돌아간다.
        postItAttachQuota.consume(authorUser, ownerUser);

        ownerOnlyVisibilityValidator.validateAndConsume(
                postitCommand.visibleToPublic(), authorUser, authorUserId, ownerUserId);

        PostIt postIt = postitCommand.toEntity();

        postIt.assignOwnerUser(ownerUser);
        postIt.assignAuthorUser(authorUser);

        PostIt registered = postitSaver.execute(postIt);

        doorActivityNotifier.notifyPostIt(ownerUserId, authorUserId, registered.getId());

        return registered;
    }

    /**
     * 이 문에 포스트잇을 붙일 자격이 있는지 확인한다.
     *
     * <p>피드 포스트잇은 남의 문에 붙이는 것이 정상이라 「문 주인 == 붙이는 사람」을 요구할 수 없다.
     * 그래서 막을 것은 소유가 아니라 <b>차단</b>이다. 차단은 어느 쪽이 걸었든 접촉을 끊기로 되어 있고,
     * 검색({@code UserRepository.searchUsers})·피드({@code findFeedCandidates})·노크
     * ({@code KnockRepository})·낙서({@code ChangeDoodleImageUseCase})가 이미 양방향으로 가리고 있다.
     * 포스트잇만 빠져 있어, 차단한 상대가 문 앞에 글을 계속 남길 수 있었다.
     *
     * <p>공개 범위 완화와 함께 고치는 이유가 있다. 「문 주인에게만 공개」는 조회 필터가 제3자에게서
     * 가려 주는 설정이라, 차단한 상대가 그것으로 남긴 글은 <b>문 주인 외에는 아무도 볼 수 없다.</b>
     * 검증을 풀어 누구나 고를 수 있게 하면서 차단만 열어 두면, 신고할 사람도 말릴 사람도 없는 통로가
     * 하나 생긴다. 두 변경은 함께 가야 한다.
     *
     * <p>수정(PATCH)에는 걸지 않는다. 이미 붙어 있는 자기 글을 고치는 일이라 새 접촉이 아니고,
     * 나중에 차단이 걸렸다고 남의 문에 있는 내 글을 고칠 수도 지울 수도 없게 만들면 오히려 정리할
     * 방법이 사라진다. 문 주인은 언제든 그 포스트잇을 지울 수 있다.
     */
    private void verifyNotBlocked(final UUID authorUserId, final UUID ownerUserId) {
        if (userBlockRepository.existsByBlockerIdAndBlockedId(ownerUserId, authorUserId)
                || userBlockRepository.existsByBlockerIdAndBlockedId(authorUserId, ownerUserId)) {
            throw new PostItBlockedException();
        }
    }
}
