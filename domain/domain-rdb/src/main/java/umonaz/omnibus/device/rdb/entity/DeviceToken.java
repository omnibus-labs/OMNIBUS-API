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

    public static final int MAX_TOKEN_LENGTH = 512;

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

    @Column(name = "last_registered_at", nullable = false)
    private LocalDateTime lastRegisteredAt;
}
