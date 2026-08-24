package umonaz.omnibus.users.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import umonaz.omnibus.users.domain.model.entity.Users;

public interface UserRepository extends JpaRepository<Users, UUID> {

    @Query(
            value =
                    """
            select distinct u
            from Users u
            left join fetch u.door d
            left join fetch u.image a
            where u.id = :id
            """)
    Optional<Users> findWithDoorById(UUID id);

    /**
     * 피드에 노출할 후보. 본인과, 차단으로 얽힌 사용자를 뺀다.
     *
     * <p>차단 행은 「blocker 가 blocked 를 차단했다」는 한 방향 사실이지만 피드에서는 양방향으로 가린다. 차단한 쪽에서만 지우면 차단당한 쪽 피드에는
     * 상대 문이 그대로 떠서 방문·노크 같은 접촉이 살아 있고, 차단이 막으려던 것이 남는다. 어느 쪽이 눌렀는지와 무관하게 둘은 서로 보이지 않는다.
     *
     * <p>「나를 차단한 사람」을 알려 주는 것과는 다르다. 목록·응답 어디에도 차단 사실을 내보내지 않고 피드 후보에서만 빠진다.
     *
     * <p>uk_user_blocks_pair(blocker, blocked) 와 idx_user_blocks_blocked 가 두 방향 조회를 모두 인덱스로 받는다.
     */
    @Query(
            value =
                    """
            select u
            from Users u
            where u.id <> :userId
              and not exists (
                  select userBlock
                  from UserBlock userBlock
                  where (userBlock.blocker.id = :userId and userBlock.blocked.id = u.id)
                     or (userBlock.blocker.id = u.id and userBlock.blocked.id = :userId)
              )
            """)
    Page<Users> findFeedCandidates(@Param("userId") UUID userId, Pageable pageable);

    @Query(
            value =
                    """
            select distinct u
            from Users u
            left join fetch u.door d
            left join fetch u.image a
            left join fetch d.doodles dd
            left join fetch d.postits dp
            left join fetch d.currentDoorDecoration cdd
            left join fetch cdd.signs s
            left join fetch cdd.paint p
            left join fetch cdd.handle h
            left join fetch s.sign ss
            left join fetch ss.image ssi
            left join fetch p.image pi
            left join fetch h.image hi
            where u.id = :id
            """)
    Optional<Users> findWithDetailsById(UUID id);

    @EntityGraph(attributePaths = {"door", "image"})
    Optional<Users> findByUserCode(final String userCode);

    @Query(
            value =
                    """
            select distinct u
            from Users u
            left join fetch u.room r
            left join fetch u.image a
            left join fetch r.currentInterior ri
            left join fetch ri.currentProps cp
            left join fetch ri.wall w
            left join fetch ri.floor f
            left join fetch cp.prop p
            left join fetch w.image wi
            left join fetch f.image fi
            where u.id = :id
            """)
    Optional<Users> findForRoomById(UUID id);

    @EntityGraph(attributePaths = {"door", "door.currentDoorDecoration", "door.user"})
    List<Users> findByIdIn(Collection<UUID> id);

    Optional<Users> findByCiHash(String ciHash);

    /**
     * prefix 가 같은 확정 고유번호 목록.
     *
     * <p>엔티티가 아니라 문자열만 뽑는다. 최대 9999건이라 영속성 컨텍스트에 사용자 전체를 올릴 이유가 없다.
     *
     * <p>{@code uk_users_userCode} 가 user_code 의 유니크 인덱스라 앞자리 일치 LIKE 는 범위 스캔으로 처리된다.
     *
     * <p>prefix 는 도메인에서 {@code ^[A-Za-z]{2,10}$} 검증을 마친 값이라 LIKE 와일드카드가 섞여 들어올 수 없다.
     */
    @Query(
            value =
                    """
            select u.userCode
            from Users u
            where u.userCode like concat(:prefix, '-%')
            """)
    List<String> findUserCodesByPrefix(@Param("prefix") String prefix);
}
