package umonaz.omnibus.relation.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.BatchSize;
import umonaz.omnibus.basic.rdb.BasicTime;
import umonaz.omnibus.relation.domain.converter.StatusConverter;
import umonaz.omnibus.relation.domain.model.constant.Status;
import umonaz.omnibus.users.domain.model.entity.Users;

@Entity
@Table(name = "relation", schema = "omnibus")
@BatchSize(size = 10)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PUBLIC)
@EqualsAndHashCode(of = "id", callSuper = false)
@Getter
@Builder
public class Relation extends BasicTime {

    /** 관계명을 지정하지 않은 관계에 붙는 기본 라벨. 컬럼 기본값(V2026.08.28)과 같은 값이다. */
    public static final String DEFAULT_RELATION_NAME = "친구";

    /** 사용자가 입력할 수 있는 관계명 길이. 앱의 「관계 수정」 입력 상한과 같다. */
    public static final int MAX_RELATION_NAME_LENGTH = 10;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "relation_id")
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "relation_owner_user_id", referencedColumnName = "id", nullable = false)
    @Setter(AccessLevel.PUBLIC)
    private Users user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "relation_target_user_id", referencedColumnName = "id", nullable = false)
    @Setter(AccessLevel.PUBLIC)
    private Users relationUser;

    @Enumerated(EnumType.STRING)
    @Convert(converter = StatusConverter.class)
    @Column(name = "status", nullable = false)
    @Builder.Default
    @Setter
    private Status status = Status.PENDING;

    // 사용자가 직접 붙이는 자유 라벨("아빠", "옛 동료" 등). 서버는 고정 분류를 두지 않는다.
    @Column(name = "relation_name", nullable = false, length = MAX_RELATION_NAME_LENGTH)
    @Builder.Default
    @Setter
    private String relationName = DEFAULT_RELATION_NAME;

    // 요청을 보낸 사용자(owner)의 '보낸 요청 목록'에서만 숨김 여부. 요청 자체의 상태(status)와는 무관하다.
    // 수락 시 생기는 역방향 관계도 owner 가 보낸 요청이 아니므로 생성 시점부터 숨김으로 둔다.
    @Column(name = "dismissed", nullable = false)
    @Builder.Default
    private boolean dismissed = false;

    // 받은 요청을 수신자(relationUser)가 확인한 시각. NULL 이면 미확인이다.
    // 발신자 쪽 상태인 dismissed 와 짝이며, 요청 자체의 상태(status)와는 무관하다.
    @Column(name = "read_at")
    private Timestamp readAt;

    public void dismiss() {
        this.dismissed = true;
    }

    /** 받은 요청을 확인 처리한다. 이미 확인한 요청의 시각은 덮어쓰지 않으므로 재호출해도 결과가 같다. */
    public void markRead() {
        if (this.readAt == null) {
            this.readAt = Timestamp.from(Instant.now());
        }
    }

    public boolean isRead() {
        return this.readAt != null;
    }
}
