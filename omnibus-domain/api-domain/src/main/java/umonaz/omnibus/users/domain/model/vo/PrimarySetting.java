package umonaz.omnibus.users.domain.model.vo;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Embeddable
@Builder
@AllArgsConstructor(access = AccessLevel.PUBLIC)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PrimarySetting {

    /** 유료 플랜 여부 */
    @Column(name = "is_premium", columnDefinition = "BOOLEAN DEFAULT FALSE")
    @Builder.Default
    private Boolean isPremium = false;

    /** 사망 여부 */
    @Column(name = "is_deceased", columnDefinition = "BOOLEAN DEFAULT FALSE")
    @Builder.Default
    private Boolean isDeceased = false;

    /** 관리자 권한 여부 */
    @Column(name = "is_admin", columnDefinition = "BOOLEAN DEFAULT FALSE")
    @Builder.Default
    private Boolean isAdmin = false;

}
