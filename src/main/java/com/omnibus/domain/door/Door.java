package com.omnibus.domain.door;

import java.util.UUID;

import com.omnibus.domain.common.BasicTime;
import com.omnibus.domain.users.Users;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 문(Door) 엔티티
 * 사용자의 문 꾸미기 정보와 동적 콘텐츠를 관리
 */
@Entity
@Table(name = "doors", schema = "omnibus")
@AllArgsConstructor(access = AccessLevel.PUBLIC)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode(of = "id", callSuper = false)
@Getter
@Builder
public class Door extends BasicTime {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    /**
     * 문 주인
     */
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", unique = true, nullable = false)
    private Users user;

    /**
     * 문 색상 (HEX 코드)
     */
    @Column(name = "color")
    private String color;

    /**
     * 문 패턴
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pattern_id")
    private DoorPattern pattern;

    /**
     * 문 손잡이
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "handle_id")
    private DoorHandle handle;

    /**
     * 낙서 정보 (DrawnLine 객체 배열)
     * JSON 형태로 저장: [{"authorUserId": "...", "path": [...], ...}]
     */
    @Column(name = "doodles_json", columnDefinition = "TEXT")
    private String doodlesJson;

    /**
     * 포스트잇 정보 (PostIt 객체 배열)
     * JSON 형태로 저장: [{"id": "...", "authorUserId": "...", ...}]
     */
    @Column(name = "postits_json", columnDefinition = "TEXT")
    private String postitsJson;

    /**
     * 광고 정보 (Ad 객체 배열)
     * JSON 형태로 저장: [{"id": "...", "adImageId": "...", ...}]
     */
    @Column(name = "ads_json", columnDefinition = "TEXT")
    private String adsJson;
    
    /**
     * 문 꾸미기 정보 업데이트
     * 
     * @param color 새로운 색상
     * @param pattern 새로운 패턴
     * @param handle 새로운 손잡이
     * @return 업데이트된 문 엔티티
     */
    public Door updateDecoration(String color, DoorPattern pattern, DoorHandle handle) {
        if (color != null) {
            this.color = color.trim();
        }
        if (pattern != null) {
            this.pattern = pattern;
        }
        if (handle != null) {
            this.handle = handle;
        }
        return this;
    }
    
    /**
     * 포스트잇 정보 업데이트
     * 
     * @param postitsJson 새로운 포스트잇 JSON 데이터
     * @return 업데이트된 문 엔티티
     */
    public Door updatePostits(String postitsJson) {
        this.postitsJson = postitsJson;
        return this;
    }
    
    /**
     * 광고 정보 업데이트
     * 
     * @param adsJson 새로운 광고 JSON 데이터
     * @return 업데이트된 문 엔티티
     */
    public Door updateAdsJson(String adsJson) {
        this.adsJson = adsJson;
        return this;
    }
    
    /**
     * 낙서 정보 업데이트
     * 
     * @param doodlesJson 새로운 낙서 JSON 데이터
     * @return 업데이트된 문 엔티티
     */
    public Door updateDoodles(String doodlesJson) {
        this.doodlesJson = doodlesJson;
        return this;
    }
}