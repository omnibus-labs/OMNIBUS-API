package umonaz.omnibus.obituary.projection;

import java.sql.Timestamp;
import java.util.Objects;
import java.util.UUID;
import umonaz.omnibus.obituary.rdb.entity.ObituaryContact;
import umonaz.omnibus.users.domain.model.entity.Users;

/**
 * 주소록에 실리는 부고 연락처 한 건.
 *
 * <p>엔티티를 그대로 컨트롤러까지 올리지 않는다. {@code open-in-view: false} 라 트랜잭션이 끝난 뒤 LAZY 연관(대상 사용자)을 건드리면
 * 응답을 직렬화하는 시점에 터진다. 트랜잭션 안에서 필요한 값만 뽑아 둔다.
 *
 * @param id 부고 연락처 ID. 삭제할 때 이 값을 되돌려 준다
 * @param name 등록자가 적은 수신자 이름. 회원이라도 회원 이름이 아니라 이 이름으로 부른다
 * @param phoneNumber 비회원 연락처. 회원이면 없다
 * @param member 아우나 회원일 때의 대상 사용자. 비회원이면 없다
 * @param createdAt 등록 시각
 */
public record ObituaryContactView(UUID id, String name, String phoneNumber, Member member, Timestamp createdAt) {

    /**
     * 주소록 항목이 가리키는 아우나 회원.
     *
     * @param userId 대상 사용자 ID
     * @param userCode 회원가입 고유번호
     */
    public record Member(UUID userId, String userCode) {

        public static Member of(final Users targetUser) {
            return new Member(targetUser.getId(), targetUser.getUserCode());
        }
    }

    public static ObituaryContactView of(final ObituaryContact contact) {
        return new ObituaryContactView(
                contact.getId(),
                contact.getName(),
                contact.getPhoneNumber(),
                Objects.isNull(contact.getTargetUser()) ? null : Member.of(contact.getTargetUser()),
                contact.getCreatedAt());
    }
}
