package umonaz.omnibus.userblock.repository;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import umonaz.omnibus.userblock.rdb.entity.UserBlock;

public interface UserBlockRepository extends JpaRepository<UserBlock, UUID> {

    /**
     * 내가 차단한 사용자 목록. 최근 차단 순.
     *
     * <p>목록 화면이 이름·고유번호·프로필 이미지를 함께 그리므로 대상 사용자와 이미지까지 한 번에 읽는다. 지연 로딩으로 두면 차단 수만큼 추가 쿼리가 나가고,
     * {@code open-in-view: false} 라 응답을 만들 때는 이미 세션이 닫혀 있다.
     *
     * <p>페이지네이션은 두지 않았다. 차단 목록은 설정 화면에서 통째로 훑는 수십 건 규모다.
     */
    @Query(
            value =
                    """
            select userBlock
            from UserBlock userBlock
            join fetch userBlock.blocked blocked
            left join fetch blocked.image
            where userBlock.blocker.id = :blockerUserId
            order by userBlock.createdAt desc
            """)
    List<UserBlock> findAllByBlockerId(@Param("blockerUserId") UUID blockerUserId);

    boolean existsByBlockerIdAndBlockedId(UUID blockerUserId, UUID blockedUserId);

    long deleteByBlockerIdAndBlockedId(UUID blockerUserId, UUID blockedUserId);
}
