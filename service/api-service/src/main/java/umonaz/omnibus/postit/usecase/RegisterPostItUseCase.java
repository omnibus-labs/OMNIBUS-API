package umonaz.omnibus.postit.usecase;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import umonaz.omnibus.postit.domain.command.PostItCommand;
import umonaz.omnibus.postit.domain.model.entity.PostIt;
import umonaz.omnibus.postit.exception.AttachOwnDoorForBiddenException;
import umonaz.omnibus.postit.exception.AttachTargetDoorNotFoundException;
import umonaz.omnibus.postit.exception.OwnerOnlyVisibilityNotAllowedException;
import umonaz.omnibus.postit.port.in.RegisterPostItService;
import umonaz.omnibus.postit.port.out.OwnerOnlyEntitlementChecker;
import umonaz.omnibus.postit.port.out.PostItSaver;
import umonaz.omnibus.relation.port.out.RelationLoader;
import umonaz.omnibus.service.annotation.UseCase;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.port.out.UserLoader;

@UseCase
@RequiredArgsConstructor
public class RegisterPostItUseCase implements RegisterPostItService {

    private final PostItSaver postitSaver;
    private final UserLoader userLoader;
    private final RelationLoader relationLoader;
    private final OwnerOnlyEntitlementChecker ownerOnlyEntitlementChecker;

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

        validateOwnerOnlyVisibility(authorUser, authorUserId, ownerUserId, postitCommand);

        PostIt postIt = postitCommand.toEntity();

        postIt.assignOwnerUser(ownerUser);
        postIt.assignAuthorUser(authorUser);

        return postitSaver.execute(postIt);
    }

    /**
     * 「문 주인에게만 공개」(visibleToPublic=false) 요청 검증.
     * 인연이면 무료 허용, 비인연이면 유료 권한(entitlement) 보유 시에만 허용한다.
     * 전체 공개(visibleToPublic=true)는 별도 검증 없이 통과한다.
     */
    private void validateOwnerOnlyVisibility(
            final Users authorUser, final UUID authorUserId, final UUID ownerUserId, final PostItCommand command) {
        if (!Boolean.FALSE.equals(command.visibleToPublic())) {
            return;
        }

        if (relationLoader.existsAcceptedBetween(authorUserId, ownerUserId)) {
            return;
        }

        if (ownerOnlyEntitlementChecker.hasOwnerOnlyVisibilityEntitlement(authorUser)) {
            return;
        }

        throw new OwnerOnlyVisibilityNotAllowedException();
    }
}
