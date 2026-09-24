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

    /**
     * 마지막 접속 시각을 갱신한다.
     *
     * <p>인증 경로가 요청마다 지나는 길이라 엔티티를 읽지 않고 컬럼 하나만 고친다. 영속성 컨텍스트를 비우는
     * 것은 같은 트랜잭션에서 뒤이어 읽는 {@code Users} 가 갱신 전 값을 들고 있지 않게 하기 위해서다.
     */
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("update Users u set u.lastLoginAt = :loggedInAt where u.id = :userId")
    int updateLastLoginAt(@Param("userId") UUID userId, @Param("loggedInAt") LocalDateTime loggedInAt);

    /**
     * 사용자 행을 잠그고 읽는다. 문을 처음 만드는 경로(문 조회의 lazy 생성, 온보딩)가 쓴다.
     *
     * <p>문은 {@code users.door_id} 한 칸에 걸려 있다. 문이 없는 것을 보고 만드는 요청이 겹치면(가입 직후 앱이 {@code GET /api/mydoor}
     * 와 온보딩을 거의 동시에 부르는 경우 등) 둘 다 새 문을 만들고, 나중에 저장한 쪽이 {@code door_id} 를 덮어써 먼저 만든 문은 아무도
     * 가리키지 않는 고아로 남는다. 잠근 채 읽으면 뒤따르는 요청은 앞 요청이 커밋될 때까지 기다렸다가 최신 행을 보므로, 이미 생긴 문을
     * 다시 만들지 않는다.
     */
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

    /**
     * 방 응답에 실리는 벽·바닥·소품을 이미지까지 함께 읽는다.
     *
     * <p>소품 이미지({@code p.image})가 빠지면 소품을 하나라도 놓은 방에서 500 이 난다. {@code RoomResponse} 는 컨트롤러에서 조립되는데
     * {@code open-in-view} 가 꺼져 있어 그 시점엔 세션이 이미 닫혀 있다. 벽·바닥은 이미지를 함께 읽으므로 소품만 터지고, 빈 방과 벽지만 바꾼 방은
     * 그냥 지나가 한동안 드러나지 않는다.
     *
     * <p>{@code interior.image_id} 가 asset 기본키를 가리키는 단일 참조라 조인 하나가 늘 뿐이다.
     */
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

    /**
     * ID 목록으로 사용자를 한 번에 읽는다.
     *
     * <p>프로필 이미지까지 함께 읽는다. 이 조회의 호출부는 포스트잇 생성·인연 수락처럼 읽어 온 사용자를 그대로
     * 응답으로 되돌려 주는 쓰기 경로라, 여기서 덜 읽으면 {@code open-in-view} 가 꺼진 상태에서 응답을 만들 때
     * 세션이 이미 닫혀 있다. 프로필 이미지가 없는 사용자는 필드가 null 이라 그냥 지나가고 등록한 사용자만
     * 터지므로, 빠져 있어도 한동안 드러나지 않는다.
     *
     * <p>{@code users.image_id} 가 asset 기본키를 가리키는 단일 참조라 조인 하나가 늘 뿐이고, 이미 함께 읽는
     * 문·문 장식보다 가볍다.
     */
    @EntityGraph(attributePaths = {"door", "door.currentDoorDecoration", "door.user", "image"})
    List<Users> findByIdIn(Collection<UUID> id);

    Optional<Users> findByCiHash(String ciHash);

    /**
     * 이름 한 칸만 읽는다. 푸시 문구에 상대 이름을 싣는 종류가 발송 직전에 쓴다.
     *
     * <p>엔티티를 읽지 않는 것은 필요한 값이 이름 하나뿐이고, 발송 경로가 받는 사람마다 도는 곳이기 때문이다. 발송과 발송 사이에 바뀐
     * 이름도 그대로 따라간다.
     *
     * <p>그 사이 탈퇴한 사용자는 행이 없어 비어 돌아오고, 이름을 채우지 않은 사용자도 마찬가지다. 호출부가 기본 문구로 대체한다.
     */
    @Query("select u.name from Users u where u.id = :id")
    Optional<String> findNameById(@Param("id") UUID id);

    /** 프로필 이미지로 이 자산을 쓰는 사용자가 있는지. 자산 회수 전 참조 확인용이다. */
    boolean existsByImage_Id(final UUID assetId);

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

    /**
     * 인연 찾기 검색 후보. 이름·고유번호는 부분 일치로, 연락처는 완전 일치로 찾는다.
     *
     * <p>연락처만 규칙이 다르다. 이름·고유번호는 상대에게 알려 주려고 있는 값이지만 번호는 그렇지 않아, 뒷자리 일부로도 걸리면 무작위 조합으로 남의 번호를
     * 훑을 수 있다. 그래서 번호 전체가 일치하고 {@code allow_phone_search} 를 켠 사용자만 이 갈래로 걸린다. 설정을 끈 사용자도 이름·고유번호로는
     * 그대로 검색된다. 가린 것은 「번호로 찾히는 것」이지 존재 자체가 아니다.
     *
     * <p>{@code setting} embeddable 이 통째로 NULL 인 예전 사용자는 {@code = true} 비교가 참이 되지 않아 자동으로 빠진다. 명시적으로
     * 켠 적이 없으니 꺼진 것으로 보는 편이 맞다.
     *
     * <p>대소문자는 양쪽을 {@code lower} 로 맞춰 비교한다. MySQL 의 {@code utf8mb4_0900_ai_ci} 는 이미 대소문자를 가리지 않지만,
     * 테스트가 도는 H2 는 가린다. 비교 규칙을 DB 콜레이션에 맡기면 같은 코드가 환경마다 다르게 동작한다.
     *
     * <p>와일드카드는 {@code !} 로 이스케이프한 패턴을 호출부가 만들어 넘긴다. {@code %} 한 글자를 검색어로 넣으면 전 사용자가 걸리기 때문이다.
     *
     * <p>차단은 피드({@link #findFeedCandidates})와 같이 양방향으로 가린다. 검색으로 상대를 찾아 문까지 갈 수 있으면 차단이 막으려던 접촉이
     * 그대로 남는다.
     *
     * <p>문이 없는 사용자는 제외한다. 검색 결과는 곧 「그 문으로 이동한다」라, 이동할 곳이 없는 온보딩 미완료 사용자는 눌러도 갈 데가 없다. 탈퇴자는 행이
     * 지워지므로 따로 거를 것이 없다.
     *
     * <p>이름·고유번호는 앞뒤 와일드카드라 인덱스를 타지 못한다. 상한(20건)으로 응답 크기만 묶어 두었고, 사용자 수가 늘어 스캔이 부담이 되면 검색 전용
     * 색인(FULLTEXT 또는 외부 검색 엔진)으로 옮겨야 한다.
     */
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
