package umonaz.omnibus.postit.usecase;

import java.util.Objects;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import umonaz.omnibus.postit.domain.command.PostItCommand;
import umonaz.omnibus.postit.domain.model.entity.PostIt;
import umonaz.omnibus.postit.mapper.PostItMapper;
import umonaz.omnibus.postit.port.in.EditPostItService;
import umonaz.omnibus.postit.port.out.PostItLoader;
import umonaz.omnibus.postit.validator.OwnerOnlyVisibilityValidator;
import umonaz.omnibus.service.annotation.UseCase;

@UseCase
@RequiredArgsConstructor
public class EditPostItUseCase implements EditPostItService {

    private final PostItLoader postitLoader;
    private final PostItMapper postitMapper;
    private final OwnerOnlyVisibilityValidator ownerOnlyVisibilityValidator;

    @Override
    @Transactional
    public PostIt patch(UUID postItId, UUID userId, PostItCommand postitCommand) {
        final PostIt loadPostIt = postitLoader.loadByIdAndAuthorDoorId(postItId, userId);

        validateVisibilityChange(loadPostIt, postitCommand);

        postitMapper.patchMap(loadPostIt, postitCommand);

        return loadPostIt;
    }

    /**
     * 전체 공개 -> 「문 주인에게만 공개」로 바꾸는 경우에만 생성과 동일한 권한을 검증한다.
     *
     * <p>이미 비공개인 포스트잇에 같은 값이 다시 와도 검증하지 않는다.
     * 다른 필드만 수정하려는 요청이 그 사이 만료된 권한 때문에 막히면 안 되기 때문이다.
     * (요청에 값이 없으면 null 이고, 이때도 기존 값이 유지되므로 검증 대상이 아니다.)
     */
    private void validateVisibilityChange(final PostIt postIt, final PostItCommand command) {
        if (!Boolean.FALSE.equals(command.visibleToPublic())) {
            return;
        }

        if (Boolean.FALSE.equals(postIt.getVisibleToPublic())) {
            return;
        }

        ownerOnlyVisibilityValidator.validate(
                command.visibleToPublic(),
                postIt.getAuthorUser(),
                postIt.getAuthorUser().getId(),
                doorOwnerId(postIt));
    }

    private UUID doorOwnerId(final PostIt postIt) {
        return Objects.isNull(postIt.getOwnerDoor())
                        || Objects.isNull(postIt.getOwnerDoor().getUser())
                ? null
                : postIt.getOwnerDoor().getUser().getId();
    }

    @Override
    @Transactional
    public void archive(UUID postitId, UUID doorId) {
        postitLoader.loadByIdAndDoorId(postitId, doorId).archive();
    }

    @Override
    @Transactional
    public void unarchive(UUID postitId, UUID doorId) {
        postitLoader.loadByIdAndDoorId(postitId, doorId).unarchive();
    }
}
