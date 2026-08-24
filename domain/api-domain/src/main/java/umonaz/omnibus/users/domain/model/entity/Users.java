package umonaz.omnibus.users.domain.model.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.BatchSize;
import umonaz.omnibus.asset.domain.model.Asset;
import umonaz.omnibus.basic.rdb.BasicTime;
import umonaz.omnibus.door.domain.model.CurrentDoorDecoration;
import umonaz.omnibus.door.domain.model.Door;
import umonaz.omnibus.relation.domain.model.Relation;
import umonaz.omnibus.room.rdb.entity.Room;
import umonaz.omnibus.users.domain.converter.GenderTypeConverter;
import umonaz.omnibus.users.domain.converter.RoleConverter;
import umonaz.omnibus.users.domain.converter.VerificationAgencyConverter;
import umonaz.omnibus.users.domain.model.constant.Gender;
import umonaz.omnibus.users.domain.model.constant.Role;
import umonaz.omnibus.users.domain.model.constant.VerificationAgency;
import umonaz.omnibus.users.domain.model.vo.NotificationSetting;
import umonaz.omnibus.users.domain.model.vo.PrimarySetting;
import umonaz.omnibus.users.domain.model.vo.Setting;

/**
 * 사용자 엔티티
 * 옴니버스 서비스의 사용자 정보를 관리하는 엔티티
 */
@Entity
@Table(
        name = "users",
        schema = "omnibus",
        // index 자동 생성
        uniqueConstraints = {
            @UniqueConstraint(
                    name = "uk_users_ci_hash",
                    columnNames = {"ci_hash"}),
            @UniqueConstraint(
                    name = "uk_users_userCode",
                    columnNames = {"user_code"})
        })
@AllArgsConstructor(access = AccessLevel.PUBLIC)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode(of = "id", callSuper = false)
@Getter
@BatchSize(size = 10)
@Builder(toBuilder = true)
public class Users extends BasicTime {

    /** 저장 용량 기본 한도 500MB. total_storage 가 비어 있는 사용자에게 적용한다. */
    public static final long DEFAULT_TOTAL_STORAGE = 524_288_000L;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JoinColumn(name = "door_id", referencedColumnName = "door_id")
    private Door door;

    @OneToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JoinColumn(name = "room_id", referencedColumnName = "room_id")
    private Room room;

    @OneToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JoinColumn(name = "image_id", referencedColumnName = "asset_id")
    private Asset image;

    @OneToMany(mappedBy = "user", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @BatchSize(size = 10)
    @Builder.Default
    private List<Relation> relation = new ArrayList<>();

    /** 사용자 이름 */
    @Column(name = "name")
    private String name;

    /** 생년월일 */
    @Column(name = "birthdate")
    private LocalDate birthdate;

    /** 휴대폰 번호 */
    @Column(name = "phone_number")
    private String phoneNumber;

    /** 성별 */
    @Column(name = "gender", nullable = false)
    @Enumerated(EnumType.STRING)
    @Convert(converter = GenderTypeConverter.class)
    private Gender gender;

    /** 성별 */
    @Column(name = "role", nullable = false)
    @Enumerated(EnumType.STRING)
    @Convert(converter = RoleConverter.class)
    @Builder.Default
    private Role role = Role.USER;

    /** 본인 인증 기관 */
    @Column(name = "verification_agency", nullable = false)
    @Enumerated(EnumType.STRING)
    @Convert(converter = VerificationAgencyConverter.class)
    private VerificationAgency verificationAgency;

    /** CI 해시 값 */
    @Column(name = "ci_hash", nullable = false)
    private String ciHash;

    /** DI 해시 값 */
    @Column(name = "di_hash", nullable = false)
    private String diHash;

    /** 사용자 고유 코드  */
    @Column(name = "user_code", unique = true)
    private String userCode;

    /** 현재 사용한 총 저장 용량 (byte) */
    @Column(name = "used_storage")
    private Long usedStorage;

    /** 현재 사용한 총 저장 용량 (byte) */
    @Column(name = "total_storage")
    private Long totalStroage;

    /** 사망 검증 시점 */
    @Column(name = "death_verified_at")
    private LocalDateTime deathVerifiedAt;

    /** 문 오픈 날짜 */
    @Column(name = "door_open_at")
    private LocalDateTime doorOpenAt;

    /** 마지막 로그인 시각 */
    @Column(name = "last_login_at")
    private LocalDateTime lastLoginAt;

    /** 사용자 중요 설정 */
    @Embedded
    private PrimarySetting primarySetting;

    /** 사용자 설정*/
    @Setter
    @Embedded
    private Setting setting;

    /**
     * 설정 embeddable 을 보장한다.
     *
     * <p>가입 로직이 setting 을 채우지 않던 시절의 사용자는 전 컬럼이 NULL 이라 Hibernate 가 이 필드를 null 로 매핑한다. 백필 마이그레이션으로 대부분
     * 해소되지만, 조회·수정 경로가 null 을 만나도 깨지지 않도록 방어한다.
     */
    /** 저장 용량 한도. 값이 없는 사용자는 기본 한도로 본다. */
    public long totalStorageOrDefault() {
        return this.totalStroage == null ? DEFAULT_TOTAL_STORAGE : this.totalStroage;
    }

    /**
     * 집계한 사용 용량을 반영한다.
     *
     * <p>used_storage 는 업로드마다 더하는 카운터가 아니라 asset 합계의 사본이다. 삭제 회수를 따로 구현하지 않아도 합계가 곧 정답이라, 조회 시점에
     * 덮어써 두면 컬럼이 실제 사용량과 어긋나지 않는다.
     */
    public Users applyUsedStorage(final long usedStorage) {
        this.usedStorage = usedStorage;
        return this;
    }

    public Setting requireSetting() {
        if (this.setting == null) {
            this.setting = Setting.createDefault();
        }
        if (this.setting.getNotificationSetting() == null) {
            this.setting.setNotificationSetting(NotificationSetting.builder().build());
        }
        return this.setting;
    }

    public Users setRelationShip(final Door door) {
        this.door = door;
        door.setUser(this);
        return this;
    }

    public Users setRelationShip(final Room room) {
        this.room = room;
        room.setUser(this);
        return this;
    }

    public Users setRelationShip(final Door door, final CurrentDoorDecoration currentDoorDecoration) {
        this.door = door;
        door.setRelationShip(currentDoorDecoration);
        door.setUser(this);
        return this;
    }

    public Users setRelationShip(final Users relationUser, final Relation relation) {
        relation.setRelationUser(relationUser);
        relation.setUser(this);
        this.relation.add(relation);
        return this;
    }
}
