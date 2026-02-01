package umonaz.omnibus.obituary.rdb.entity;

import java.util.UUID;

import umonaz.omnibus.basic.rdb.BasicTime;
import umonaz.omnibus.users.domain.model.entity.Users;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 부고 연락처 엔티티
 * 사용자가 사망 시 부고를 전달받을 연락처 정보를 관리
 */
@Entity
@Table(name = "obituary_contacts", schema = "omnibus")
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
    @JoinColumn(name = "owner_user_id", nullable = false)
    private Users ownerUser;

    /**
     * 수신자의 이름
     */
    @Column(name = "name", nullable = false)
    private String name;

    /**
     * 일반 연락처 (옴니버스 비회원)
     * phoneNumber와 targetUser 중 하나는 반드시 존재해야 함
     */
    @Column(name = "phone_number")
    private String phoneNumber;

    /**
     * 옴니버스 회원일 경우 해당 유저
     * phoneNumber와 targetUser 중 하나는 반드시 존재해야 함
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "target_user_id")
    private Users targetUser;
    
    /**
     * 부고 연락처 정보 업데이트
     * 
     * @param name 새로운 이름
     * @param phoneNumber 새로운 전화번호 (옵션)
     * @param targetUser 새로운 대상 사용자 (옵션)
     * @return 업데이트된 부고 연락처 엔티티
     */
    public ObituaryContact updateContact(String name, String phoneNumber, Users targetUser) {
        if (name != null && !name.trim().isEmpty()) {
            this.name = name.trim();
        }
        this.phoneNumber = phoneNumber;
        this.targetUser = targetUser;
        return this;
    }
}