package com.omnibus.domain.me;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import com.omnibus.domain.BasicTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 사용자 엔티티
 * 옴니버스 서비스의 사용자 정보를 관리하는 엔티티
 */
@Entity
@Table(name = "users", schema = "omnibus")
@AllArgsConstructor(access = AccessLevel.PUBLIC)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode(of = "id", callSuper = false)
@Getter
@Builder
public class User extends BasicTime {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    /** 본인인증 CI 해시값 */
    @Column(name = "ci_hash", unique = true)
    private String ciHash;

    /** 본인인증 DI 해시값 */
    @Column(name = "di_hash", unique = true)
    private String diHash;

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
    @Column(name = "gender")
    private String gender;

    /** 공개용 고유 식별자 (예: M8X9K3) */
    @Column(name = "public_identifier", unique = true)
    private String publicIdentifier;

    /** 프로필 이미지 URL */
    @Column(name = "profile_image_url", columnDefinition = "TEXT")
    private String profileImageUrl;

    /** 현재 사용한 총 저장 용량 (byte) */
    @Column(name = "used_storage")
    private Long usedStorage;

    /** 유료 플랜 여부 */
    @Column(name = "is_premium")
    @Builder.Default
    private Boolean isPremium = false;

    /** 사망 여부 */
    @Column(name = "is_deceased")
    @Builder.Default
    private Boolean isDeceased = false;

    /** 사망 검증 시점 */
    @Column(name = "death_verified_at")
    private LocalDateTime deathVerifiedAt;

    /** 문 오픈 날짜 */
    @Column(name = "door_open_at")
    private LocalDateTime doorOpenAt;

    /** 관리자 권한 여부 */
    @Column(name = "is_admin")
    @Builder.Default
    private Boolean isAdmin = false;

    /** 마지막 로그인 시각 */
    @Column(name = "last_login_at")
    private LocalDateTime lastLoginAt;
    
}
