package com.omnibus.domain.door;

import java.util.UUID;

import com.omnibus.domain.common.BasicTime;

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
 * 문 패턴 마스터 엔티티
 * 관리자가 관리하는 문 꾸미기용 패턴 정보
 */
@Entity
@Table(name = "door_patterns", schema = "omnibus")
@AllArgsConstructor(access = AccessLevel.PUBLIC)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode(of = "id", callSuper = false)
@Getter
@Builder
public class DoorPattern extends BasicTime {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    /**
     * 패턴 이름 (관리자용)
     */
    @Column(name = "name", nullable = false)
    private String name;

    /**
     * 패턴 미리보기 이미지 URL
     */
    @Column(name = "image_url", nullable = false, columnDefinition = "TEXT")
    private String imageUrl;

    /**
     * 가격 (0이면 무료)
     */
    @Column(name = "price")
    @Builder.Default
    private Integer price = 0;

    /**
     * 판매 여부
     */
    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;
}