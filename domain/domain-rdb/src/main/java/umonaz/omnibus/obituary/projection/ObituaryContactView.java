package umonaz.omnibus.obituary.projection;

import java.sql.Timestamp;
import java.util.Objects;
import java.util.UUID;
import umonaz.omnibus.obituary.rdb.entity.ObituaryContact;
import umonaz.omnibus.users.domain.model.entity.Users;

public record ObituaryContactView(UUID id, String name, String phoneNumber, Member member, Timestamp createdAt) {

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
