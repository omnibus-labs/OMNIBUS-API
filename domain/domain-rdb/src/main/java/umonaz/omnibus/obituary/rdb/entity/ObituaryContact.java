package umonaz.omnibus.obituary.rdb.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import umonaz.omnibus.basic.rdb.BasicTime;
import umonaz.omnibus.users.domain.model.entity.Users;

// 부고 연락처 엔티티 사용자가 사망 시 부고를 전달받을 연락처 정보를 관리
@Entity
@Table(
        name = "obituary_contacts",
        schema = "omnibus",
        uniqueConstraints = {
            @UniqueConstraint(
                    name = "uk_obituary_contacts_owner_phone",
                    columnNames = {"owner_user_id", "phone_number"}),
            @UniqueConstraint(
                    name = "uk_obituary_contacts_owner_target",
                    columnNames = {"owner_user_id", "target_user_id"})
        })
@AllArgsConstructor(access = AccessLevel.PUBLIC)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode(of = "id", callSuper = false)
@Getter
@Builder
public class ObituaryContact extends BasicTime {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    /**
     * 부고 연락처 소유자 (부고를 전달하는 사람)
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "owner_user_id", nullable = false)
    private Users ownerUser;

    /**
     * 수신자의 이름
     */
    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "phone_number")
    private String phoneNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "target_user_id")
    private Users targetUser;

    public static ObituaryContact ofPhoneNumber(final Users ownerUser, final String name, final String phoneNumber) {
        return ObituaryContact.builder()
                .ownerUser(ownerUser)
                .name(name)
                .phoneNumber(phoneNumber)
                .build();
    }

    public static ObituaryContact ofMember(final Users ownerUser, final String name, final Users targetUser) {
        return ObituaryContact.builder()
                .ownerUser(ownerUser)
                .name(name)
                .targetUser(targetUser)
                .build();
    }

    public ObituaryContact updateContact(String name, String phoneNumber, Users targetUser) {
        if (name != null && !name.trim().isEmpty()) {
            this.name = name.trim();
        }
        this.phoneNumber = phoneNumber;
        this.targetUser = targetUser;
        return this;
    }
}
