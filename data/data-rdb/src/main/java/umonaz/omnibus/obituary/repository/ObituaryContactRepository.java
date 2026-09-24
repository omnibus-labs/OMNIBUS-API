package umonaz.omnibus.obituary.repository;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import umonaz.omnibus.obituary.rdb.entity.ObituaryContact;

/**
 * 부고 연락처(설정 &gt; 주소록) Repository.
 *
 * <p>모든 조회는 소유자 기준이다. 주소록은 남에게 보이지 않는 목록이라 소유자 없이 읽는 경로를 두지 않는다.
 */
@Repository
public interface ObituaryContactRepository extends JpaRepository<ObituaryContact, UUID> {

    /**
     * 내 주소록 전체. 최근 등록 순.
     *
     * <p>목록 화면이 회원 항목의 고유번호를 함께 그리므로 대상 사용자까지 한 번에 읽는다. 지연 로딩으로 두면 항목 수만큼 추가 쿼리가 나가고,
     * {@code open-in-view: false} 라 응답을 만들 때는 이미 세션이 닫혀 있다.
     *
     * <p>페이지네이션은 두지 않았다. 주소록은 설정 화면에서 통째로 훑는 수십 건 규모다.
     */
    @Query(
            value =
                    """
            select obituaryContact
            from ObituaryContact obituaryContact
            left join fetch obituaryContact.targetUser
            where obituaryContact.ownerUser.id = :ownerUserId
            order by obituaryContact.createdAt desc
            """)
    List<ObituaryContact> findAllByOwnerId(@Param("ownerUserId") UUID ownerUserId);

    /**
     * 내 주소록 인원 수.
     *
     * <p>방 장식처럼 개수만 쓰는 화면이 목록 전체를 끌어오지 않도록 따로 둔다.
     */
    long countByOwnerUserId(UUID ownerUserId);

    boolean existsByOwnerUserIdAndPhoneNumber(UUID ownerUserId, String phoneNumber);

    boolean existsByOwnerUserIdAndTargetUserId(UUID ownerUserId, UUID targetUserId);
}
