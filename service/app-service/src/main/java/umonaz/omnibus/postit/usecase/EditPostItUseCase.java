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

    /**
     * 포스트잇을 수정한다. 요청자가 누구냐에 따라 고칠 수 있는 것이 다르다.
     *
     * <ul>
     *   <li>작성자 — 내용·색·공개 범위. 위치는 못 옮긴다(postIt-006)
     *   <li>문 주인 — 위치만. 남이 쓴 글을 대신 고칠 수는 없다(postIt-007)
     *   <li>그 외 — 없는 것으로 취급(postIt-001)
     * </ul>
     *
     * <p>위치를 붙일 때 한 번만 정하게 한 것은, 남의 문에 붙인 사람이 나중에 자리를 바꾸면 문 주인이 정리해
     * 둔 배치가 그 사람 마음대로 흐트러지기 때문이다. 반대로 문 주인에게 내용까지 열어 주면 남의 말을 대신
     * 바꿔 쓰는 셈이 된다.
     */
    @Override
    @Transactional
    public PostIt patch(UUID postItId, UUID userId, PostItCommand postitCommand) {
        final PostIt loadPostIt = postitLoader.loadEditableById(postItId, userId);

        if (loadPostIt.isAuthoredBy(userId)) {
            return patchAsAuthor(loadPostIt, postitCommand);
        }
        return patchAsDoorOwner(loadPostIt, postitCommand);
    }

    /** 작성자 경로 — 위치를 뺀 나머지를 고친다. */
    private PostIt patchAsAuthor(final PostIt postIt, final PostItCommand command) {
        if (command.hasPosition()) {
            throw new PostItPositionEditForbiddenException();
        }

        validateVisibilityChange(postIt, command);

        postitMapper.patchMap(postIt, command);

        return postIt;
    }

    /**
     * 문 주인 경로 — 위치만 옮긴다.
     *
     * <p>위치가 없는 요청은 바꿀 것이 없다는 뜻이라 그대로 통과시킨다(작성자가 빈 요청을 보낼 때와 같다).
     * 일반 수정 경로를 타지 않고 {@code moveTo} 로 좌표만 덮는 것은, 요청에 위치 말고 아무것도 없어야
     * 한다는 규칙을 코드 형태로 못 박기 위해서다.
     */
    private PostIt patchAsDoorOwner(final PostIt postIt, final PostItCommand command) {
        if (command.hasFieldsOtherThanPosition()) {
            throw new PostItOwnerCanEditPositionOnlyException();
        }

        if (command.hasPosition()) {
            postIt.moveTo(command.positionParam().toEntity());
        }

        return postIt;
    }

    /**
     * 전체 공개 -> 「문 주인에게만 공개」로 바꾸는 경우에만 생성과 동일한 권한을 검증하고 차감한다.
     *
     * <p>이미 비공개인 포스트잇에 같은 값이 다시 와도 검증하지 않는다. 다른 필드만 수정하려는 요청이 그 사이
     * 소진된 권한 때문에 막히면 안 되고, 무엇보다 <b>내용만 고칠 때마다 크레딧이 한 번씩 빠지면</b> 안 된다.
     * 값을 내는 것은 「비공개로 바꾸는 행위」 한 번이지 그 뒤의 수정이 아니다.
     * (요청에 값이 없으면 null 이고, 이때도 기존 값이 유지되므로 검증 대상이 아니다.)
     *
     * <p>비공개 -> 전체 공개로 되돌린 뒤 다시 비공개로 바꾸면 그때는 한 번 더 낸다. 그 시점에는 실제로
     * 「전체 공개인 포스트잇을 비공개로 바꾸는」 요청이라, 생성과 구분할 이유가 없다.
     */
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
