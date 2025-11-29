package umonaz.omnibus.advertisement.rdb.entity;

import java.time.LocalDateTime;
import java.util.UUID;

import umonaz.omnibus.basic.rdb.BasicTime;
import umonaz.omnibus.users.rdb.entity.Users;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 광고 전단지 엔티티
 * 1일 이상 미접속한 사용자의 문에 자동으로 붙여지는 광고를 관리
 */
@Entity
@Table(name = "advertisements", schema = "omnibus")
@AllArgsConstructor(access = AccessLevel.PUBLIC)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode(of = "id", callSuper = false)
@Getter
@Builder
public class Advertisement extends BasicTime {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    /**
     * 광고가 붙여진 문의 소유자
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private Users user;

    /**
     * 광고 이미지 URL
     */
    @Column(name = "image_url", nullable = false, columnDefinition = "TEXT")
    private String imageUrl;

    /**
     * 광고 제목
     */
    @Column(name = "title", nullable = false)
    private String title;

    /**
     * 광고 내용
     */
    @Column(name = "content", columnDefinition = "TEXT")
    private String content;

    /**
     * 광고 링크 URL
     */
    @Column(name = "link_url", columnDefinition = "TEXT")
    private String linkUrl;

    /**
     * 광고 위치 X 좌표
     */
    @Column(name = "position_x")
    @Builder.Default
    private Integer positionX = 0;

    /**
     * 광고 위치 Y 좌표
     */
    @Column(name = "position_y")
    @Builder.Default
    private Integer positionY = 0;


    /**
     * 광고 만료 시점 (선택적)
     */
    @Column(name = "expires_at")
    private LocalDateTime expiresAt;

    /**
     * 광고 활성화 여부
     */
    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    /**
     * 광고 타입 (예: PROMOTIONAL, SYSTEM, EVENT 등)
     */
    @Column(name = "ad_type")
    private String adType;

    /**
     * 광고 우선순위 (높을수록 우선)
     */
    @Column(name = "priority")
    @Builder.Default
    private Integer priority = 1;

    /**
     * 광고 시청 여부
     */
    @Column(name = "is_watched")
    @Builder.Default
    private Boolean isWatched = false;

    /**
     * 광고를 시청한 사용자 ID
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "watched_by_user_id")
    private Users watchedByUser;

    /**
     * 광고 시청 완료 시점
     */
    @Column(name = "watched_at")
    private LocalDateTime watchedAt;

    /**
     * 광고 위치 업데이트
     * 
     * @param dx x 좌표 (상대 좌표, 0.0 ~ 1.0)
     * @param dy y 좌표 (상대 좌표, 0.0 ~ 1.0)
     * @return 업데이트된 광고 엔티티
     */
    public Advertisement updatePosition(Double dx, Double dy) {
        // 상대 좌표를 픽셀 좌표로 변환 (예: 문 크기 가정 400x600)
        this.positionX = (int) Math.round(dx * 400);
        this.positionY = (int) Math.round(dy * 600);
        return this;
    }

    /**
     * 픽셀 좌표를 상대 좌표로 변환
     * 
     * @return [dx, dy] 배열
     */
    public double[] getRelativePosition() {
        double dx = this.positionX != null ? this.positionX / 400.0 : 0.0;
        double dy = this.positionY != null ? this.positionY / 600.0 : 0.0;
        return new double[]{dx, dy};
    }

    /**
     * 광고 시청 완료 처리
     * 
     * @param watchedByUser 광고를 시청한 사용자
     * @return 업데이트된 광고 엔티티
     */
    public Advertisement markAsWatched(Users watchedByUser) {
        this.isWatched = true;
        this.watchedByUser = watchedByUser;
        this.watchedAt = LocalDateTime.now();
        return this;
    }

    /**
     * 광고가 이미 시청되었는지 확인
     * 
     * @return 시청 여부
     */
    public boolean hasBeenWatched() {
        return Boolean.TRUE.equals(this.isWatched);
    }
}