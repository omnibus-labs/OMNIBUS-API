package umonaz.omnibus.users.repository;

import jakarta.persistence.LockModeType;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import umonaz.omnibus.users.domain.model.entity.Users;

public interface UserRepository extends JpaRepository<Users, UUID> {

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("update Users u set u.lastLoginAt = :loggedInAt where u.id = :userId")
    int updateLastLoginAt(@Param("userId") UUID userId, @Param("loggedInAt") LocalDateTime loggedInAt);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from Users u where u.id = :id")
    Optional<Users> findForUpdateById(@Param("id") UUID id);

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
            left join fetch d.doodleImage ddi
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
            left join fetch p.image pi
            where u.id = :id
            """)
    Optional<Users> findForRoomById(UUID id);

    @EntityGraph(attributePaths = {"door", "door.currentDoorDecoration", "door.user", "image"})
    List<Users> findByIdIn(Collection<UUID> id);

    Optional<Users> findByCiHash(String ciHash);

    @Query("select u.name from Users u where u.id = :id")
    Optional<String> findNameById(@Param("id") UUID id);

    boolean existsByImage_Id(final UUID assetId);

    @Query(
            value =
                    """
            select u.userCode
            from Users u
            where u.userCode like concat(:prefix, '-%')
            """)
    List<String> findUserCodesByPrefix(@Param("prefix") String prefix);

    @Query(
            value =
                    """
            select distinct u
            from Users u
            join fetch u.door d
            left join fetch u.image a
            where u.id <> :viewerUserId
              and (
                  lower(u.name) like :keyword escape '!'
                  or lower(u.userCode) like :keyword escape '!'
                  or (u.phoneNumber = :phoneNumber and u.setting.allowPhoneSearch = true)
              )
              and not exists (
                  select userBlock
                  from UserBlock userBlock
                  where (userBlock.blocker.id = :viewerUserId and userBlock.blocked.id = u.id)
                     or (userBlock.blocker.id = u.id and userBlock.blocked.id = :viewerUserId)
              )
            order by u.name asc, u.userCode asc
            """)
    List<Users> searchUsers(
            @Param("viewerUserId") UUID viewerUserId,
            @Param("keyword") String keyword,
            @Param("phoneNumber") String phoneNumber,
            Pageable pageable);
}
