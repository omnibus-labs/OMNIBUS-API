package umonaz.omnibus.doodle.service;

import java.util.UUID;
import umonaz.omnibus.asset.domain.model.Asset;
import umonaz.omnibus.doodle.domain.command.DoodleContentCommand;
import umonaz.omnibus.doodle.domain.model.entity.Doodles;
import umonaz.omnibus.file.UploadFile;

public interface DoodleService {

    public Doodles createDoodle(
            final String authorUserId, final String ownerUserId, final DoodleContentCommand doodlesCommand);

    /**
     * 피드에서 남의 문에 낙서한다. 문 주인이 아니어도 올릴 수 있다.
     *
     * @param doorId 낙서를 붙일 문
     * @param uploaderId 낙서를 올린 사용자
     */
    Asset saveDoodleImage(final UUID doorId, final UUID uploaderId, final UploadFile image);

    /**
     * MY DOOR 에서 내 문의 낙서를 고쳐 저장한다(지우개 포함).
     *
     * <p>문 id 를 받지 않는다. 대상은 로그인 사용자 본인의 문으로만 정해지므로 남의 문을 지목할 경로가
     * 없고, 소유자 검증을 따로 두지 않아도 된다. 무료 지우개 차감(POST /api/mydoor/eraser/use)과 같은
     * 규칙이다.
     *
     * <p>문이 아직 없으면 만들어 준다. 조회(GET /api/mydoor)와 같은 규칙이라, 문을 만들지 않은 사용자가
     * 낙서만 저장하지 못하는 일이 없다.
     */
    Asset saveMyDoodleImage(final String userId, final UploadFile image);

    /** MY DOOR 에서 내 문의 낙서를 통째로 지운다. 대상 판정은 {@link #saveMyDoodleImage} 와 같다. */
    void deleteMyDoodleImage(final String userId);
}
