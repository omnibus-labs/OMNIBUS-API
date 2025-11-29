package umonaz.omnibus.advertisement.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import umonaz.omnibus.advertisement.rdb.entity.Advertisement;
import umonaz.omnibus.users.rdb.entity.Users;

/**
 * 광고 전단지 Repository
 */
@Repository
public interface AdvertisementRepository extends JpaRepository<Advertisement, UUID> {

    /**
     * 특정 사용자의 활성화된 광고 목록 조회
     * 
     * @param user 사용자
     * @return 활성화된 광고 목록
     */
    List<Advertisement> findByUserAndIsActiveTrueOrderByPriorityDesc(Users user);

    /**
     * 만료된 광고 목록 조회
     * 
     * @param now 현재 시각
     * @return 만료된 광고 목록
     */
    List<Advertisement> findByExpiresAtBeforeAndIsActiveTrue(LocalDateTime now);

    /**
     * 특정 사용자에게 오늘 생성된 광고가 있는지 확인
     * 
     * @param user 사용자
     * @param startOfDay 오늘 시작 시각
     * @param endOfDay 오늘 끝 시각
     * @return 오늘 생성된 광고 존재 여부
     */
    @Query("SELECT COUNT(a) > 0 FROM Advertisement a WHERE a.user = :user AND a.createdAt BETWEEN :startOfDay AND :endOfDay")
    boolean existsByUserAndCreatedAtBetween(@Param("user") Users user, 
                                          @Param("startOfDay") java.sql.Timestamp startOfDay, 
                                          @Param("endOfDay") java.sql.Timestamp endOfDay);

    /**
     * 특정 기간 동안 생성된 광고 개수 조회
     * 
     * @param startDate 시작 날짜
     * @param endDate 끝 날짜
     * @return 광고 개수
     */
    @Query("SELECT COUNT(a) FROM Advertisement a WHERE a.createdAt BETWEEN :startDate AND :endDate")
    long countByCreatedAtBetween(@Param("startDate") java.sql.Timestamp startDate, 
                                @Param("endDate") java.sql.Timestamp endDate);

    /**
     * 시청 가능한 광고 목록 조회
     * 활성화되어 있고 아직 시청되지 않은 광고들을 반환
     * 
     * @return 시청 가능한 광고 목록
     */
    @Query("SELECT a FROM Advertisement a WHERE a.isActive = true AND a.isWatched = false ORDER BY a.createdAt DESC")
    List<Advertisement> findWatchableAdvertisements();

    /**
     * 특정 사용자가 시청한 광고 목록 조회
     * 
     * @param user 사용자
     * @return 시청한 광고 목록
     */
    List<Advertisement> findByWatchedByUserAndIsWatchedTrueOrderByWatchedAtDesc(Users user);

    /**
     * 시청되지 않은 활성 광고 개수 조회
     * 
     * @return 시청 가능한 광고 개수
     */
    @Query("SELECT COUNT(a) FROM Advertisement a WHERE a.isActive = true AND a.isWatched = false")
    long countWatchableAdvertisements();

    /**
     * 특정 사용자의 활성화된 광고 개수 조회
     * 
     * @param user 사용자
     * @return 활성화된 광고 개수
     */
    int countByUserAndIsActiveTrue(Users user);
}