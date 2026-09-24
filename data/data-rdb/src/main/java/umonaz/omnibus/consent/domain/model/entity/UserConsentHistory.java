package umonaz.omnibus.consent.domain.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.BatchSize;
import umonaz.omnibus.basic.rdb.BasicTime;
import umonaz.omnibus.consent.domain.model.constant.ConsentType;

/**
 * 동의 증적(履歷). 사용자가 언제·어떤 버전의 문서에·어떤 환경에서 동의했는지를 append-only 로 남긴다.
 *
 * <p>users 테이블과 FK 로 묶지 않는다. 증적 테이블은 대상 엔티티의 생명주기와 분리해 두는 편이 삭제 순서 제약을 만들지 않기 때문이다. 탈퇴 시에는 개인정보 파기 원칙에 따라
 * {@code UserDeleter} 가 명시적으로 함께 지운다.
 */
@Entity
@Table(name = "user_consent_history", schema = "omnibus")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PUBLIC)
@EqualsAndHashCode(of = "id", callSuper = false)
@BatchSize(size = 20)
@Builder
@Getter
public class UserConsentHistory extends BasicTime {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "user_consent_history_id")
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Enumerated(EnumType.STRING)
    @Column(name = "consent_type", nullable = false)
    private ConsentType consentType;

    /** 동의(true) / 미동의·철회(false) */
    @Column(name = "agreed", nullable = false)
    private Boolean agreed;

    /** 동의한 문서의 버전. 선택 동의(MARKETING/AD) 는 문서가 없어 null 이다. */
    @Column(name = "version")
    private String version;

    /** 동의 시각. 클라이언트 시각을 믿지 않고 서버 시각을 쓴다. */
    @Column(name = "consented_at", nullable = false)
    private LocalDateTime consentedAt;

    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    @Column(name = "user_agent", length = 512)
    private String userAgent;

    public static UserConsentHistory of(
            final UUID userId,
            final ConsentType consentType,
            final Boolean agreed,
            final String version,
            final ConsentContext context) {
        return UserConsentHistory.builder()
                .userId(userId)
                .consentType(consentType)
                .agreed(agreed)
                .version(version)
                .consentedAt(LocalDateTime.now())
                .ipAddress(context == null ? null : context.ipAddress())
                .userAgent(context == null ? null : context.userAgent())
                .build();
    }
}
