package umonaz.omnibus.obituary.repository;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import umonaz.omnibus.obituary.rdb.entity.ObituaryContact;
import umonaz.omnibus.users.domain.model.entity.Users;


/**
 * ObituaryContact 엔티티 Repository
 * 부고 연락처 관련 데이터베이스 접근을 담당
 */
@Repository
public interface ObituaryContactRepository extends JpaRepository<ObituaryContact, UUID> {
    
    /**
     * 소유자별 부고 연락처 목록 조회
     * 
     * @param ownerUser 소유자 사용자
     * @return 부고 연락처 목록
     */
    @Query("SELECT oc FROM ObituaryContact oc " +
           "LEFT JOIN FETCH oc.targetUser tu " +
           "WHERE oc.ownerUser = :ownerUser " +
           "ORDER BY oc.createdAt DESC")
    List<ObituaryContact> findByOwnerUserOrderByCreatedAtDesc(@Param("ownerUser") Users ownerUser);
    
    /**
     * 소유자와 대상 사용자로 부고 연락처 조회
     * 중복 방지용
     * 
     * @param ownerUser 소유자 사용자
     * @param targetUser 대상 사용자
     * @return 부고 연락처 (있는 경우)
     */
    List<ObituaryContact> findByOwnerUserAndTargetUser(Users ownerUser, Users targetUser);
    
    /**
     * 소유자와 전화번호로 부고 연락처 조회
     * 중복 방지용
     * 
     * @param ownerUser 소유자 사용자
     * @param phoneNumber 전화번호
     * @return 부고 연락처 (있는 경우)
     */
    List<ObituaryContact> findByOwnerUserAndPhoneNumber(Users ownerUser, String phoneNumber);
    
    /**
     * 소유자별 부고 연락처 개수 조회
     * 
     * @param ownerUser 소유자 사용자
     * @return 부고 연락처 개수
     */
    int countByOwnerUser(Users ownerUser);
}