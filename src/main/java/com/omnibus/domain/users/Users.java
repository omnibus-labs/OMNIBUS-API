package com.omnibus.domain.users;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.hibernate.annotations.BatchSize;

import com.omnibus.domain.assets.Assets;
import com.omnibus.domain.common.BasicTime;
import com.omnibus.domain.door.Door;
import com.omnibus.domain.door.current.CurrentDoorDecoration;
import com.omnibus.domain.interior.Interior;
import com.omnibus.domain.relation.Relation;
import com.omnibus.domain.room.Room;
import com.omnibus.domain.room.current.CurrentInterior;
import com.omnibus.domain.users.constant.Gender;
import com.omnibus.domain.users.converter.GenderTypeConverter;
import com.omnibus.domain.users.vo.PrimarySetting;
import com.omnibus.domain.users.vo.Setting;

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
@BatchSize(size = 10)
@Builder
public class Users extends BasicTime {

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
    @JoinColumn(name = "assets_id", referencedColumnName = "assets_id")
    private Assets image;

    @OneToMany(mappedBy = "user",fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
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

    /** 사용자 고유 코드  */
    @Column(name = "user_code")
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
    @Embedded
    private Setting setting;

    public Users setRelationShip(final Door door){
        this.door = door;
        door.setUser(this);
        return this;
    }

    public Users setRelationShip(final Room room){
        this.room = room;
        room.setUser(this);
        return this;
    }

    public Users setRelationShip(final Door door,final CurrentDoorDecoration currentDoorDecoration){
        this.door = door;
        door.setRelationShip(currentDoorDecoration);
        door.setUser(this);
        return this;
    }

    public Users setRelationShip(final Users relationUser,final Relation relation){
        relation.setRelationUser(relationUser);
        relation.setUser(this);
        this.relation.add(relation);
        return this;
    }
}
