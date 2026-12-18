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

    @Column(name = "version")
    private String version;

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
