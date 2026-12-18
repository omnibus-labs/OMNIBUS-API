package umonaz.omnibus.postit.usecase;

import java.util.Objects;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import umonaz.omnibus.postit.domain.command.PostItCommand;
import umonaz.omnibus.postit.domain.model.entity.PostIt;
import umonaz.omnibus.postit.exception.PostItOwnerCanEditPositionOnlyException;
import umonaz.omnibus.postit.exception.PostItPositionEditForbiddenException;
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
        final PostIt loadPostIt = postitLoader.loadEditableById(postItId, userId);

        if (loadPostIt.isAuthoredBy(userId)) {
            return patchAsAuthor(loadPostIt, postitCommand);
        }
        return patchAsDoorOwner(loadPostIt, postitCommand);
    }

    private PostIt patchAsAuthor(final PostIt postIt, final PostItCommand command) {
        if (command.hasPosition()) {
            throw new PostItPositionEditForbiddenException();
        }

        validateVisibilityChange(postIt, command);

        postitMapper.patchMap(postIt, command);

        return postIt;
    }

    private PostIt patchAsDoorOwner(final PostIt postIt, final PostItCommand command) {
        if (command.hasFieldsOtherThanPosition()) {
            throw new PostItOwnerCanEditPositionOnlyException();
        }

        if (command.hasPosition()) {
            postIt.moveTo(command.positionParam().toEntity());
        }

        return postIt;
    }

    private void validateVisibilityChange(final PostIt postIt, final PostItCommand command) {
        if (!Boolean.FALSE.equals(command.visibleToPublic())) {
            return;
        }

        if (Boolean.FALSE.equals(postIt.getVisibleToPublic())) {
            return;
        }

        ownerOnlyVisibilityValidator.validateAndConsume(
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
