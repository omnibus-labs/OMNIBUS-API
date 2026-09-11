package umonaz.omnibus.device.rdb.entity;

import jakarta.persistence.Column;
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
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import umonaz.omnibus.basic.rdb.BasicTime;
import umonaz.omnibus.device.rdb.constant.DevicePlatform;
import umonaz.omnibus.users.domain.model.entity.Users;

/**
 * 푸시를 받을 기기 하나. FCM 이 기기(앱 설치)마다 발급한 등록 토큰을 사용자에게 묶어 둔다.
 *
 * <p><b>토큰 하나에 행 하나</b>다. 같은 기기에서 계정을 바꾸면 토큰은 그대로이고 주인만 바뀌어야 한다. 사용자별로
 * 행을 두면 이전 계정의 행이 남아, 로그아웃한 사람의 알림이 지금 쓰는 사람의 잠금화면에 뜬다.
 *
 * <p>쓰기는 JPA 를 거치지 않는다. 등록은 「없으면 넣고 있으면 주인·시각을 바꾼다」인데, 조회하고 저장하는 방식이면
 * 앱이 기동과 토큰 갱신 콜백에서 거의 동시에 부를 때 두 번째가 유니크 키 위반으로 트랜잭션을 되돌린다. 한 문장으로
 * 끝내는 {@code DeviceTokenRepository#register} 를 쓴다.
 *
 * <p>{@link #lastRegisteredAt} 은 FCM 이 권하는 「토큰과 함께 남기는 시각」이다. 앱이 켜질 때마다 갱신되므로 오래
 * 갱신되지 않은 토큰은 지운 앱이나 버려진 기기의 것이다.
 */
@Entity
@Table(
        name = "device_tokens",
        schema = "omnibus",
        uniqueConstraints = @UniqueConstraint(name = "uk_device_tokens_token", columnNames = "token"))
@AllArgsConstructor(access = AccessLevel.PUBLIC)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode(of = "id", callSuper = false)
@Getter
@Builder(toBuilder = true)
public class DeviceToken extends BasicTime {

    /** 토큰 길이 상한. 지금 FCM 토큰은 150~200자지만 길이를 보장하지 않아 넉넉히 둔다. 컬럼 정의와 같은 값이다. */
    public static final int MAX_TOKEN_LENGTH = 512;

    /**
     * 한 사용자가 가질 수 있는 토큰 수.
     *
     * <p>상한이 없으면 로그인한 사용자 한 명이 토큰을 무한히 올려, 그 사람에게 가는 알림 한 건이 그만큼의 FCM 호출이
     * 된다. 휴대폰·태블릿을 바꿔 가며 쓰는 경우를 넉넉히 덮는 수다. 넘으면 가장 오래 갱신되지 않은 것부터 지운다.
     */
    public static final int MAX_TOKENS_PER_USER = 5;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "device_token_id")
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", referencedColumnName = "id", nullable = false)
    private Users user;

    @Column(name = "token", length = MAX_TOKEN_LENGTH, nullable = false)
    private String token;

    @Enumerated(EnumType.STRING)
    @Column(name = "platform", length = 10, nullable = false)
    private DevicePlatform platform;

    /** 앱이 이 토큰을 마지막으로 올린 시각. */
    @Column(name = "last_registered_at", nullable = false)
    private LocalDateTime lastRegisteredAt;
}
