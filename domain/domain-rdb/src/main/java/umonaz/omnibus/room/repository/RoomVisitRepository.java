package umonaz.omnibus.room.repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import umonaz.omnibus.room.projection.RoomVisitCount;
import umonaz.omnibus.room.rdb.entity.RoomVisit;

public interface RoomVisitRepository extends JpaRepository<RoomVisit, UUID> {

    /**
     * 오늘 이 방문을 기록하고, 실제로 넣은 행 수를 돌려준다. 이미 오늘 기록이 있으면 0 이다.
     *
     * <p>조회와 삽입을 한 문장에 둔 것은 문을 연달아 두드리는 조작이 실제로 일어나기 때문이다. 「오늘 기록이 있는지」 보고 저장하면 두 요청이 같은 답을
     * 읽어 두 행이 들어가고, 하루 한 번이라는 규칙이 유니크 키 위반으로만 드러난다. 그 예외는 조회 트랜잭션을 통째로 되돌린다.
     *
     * <p>INSERT IGNORE 는 uk_room_visits_daily 에 걸린 행을 조용히 버린다. 중복 방문은 실패가 아니라 정상 흐름이라 예외로 만들지 않는다.
     *
     * <p>식별자와 시각을 호출부에서 넘기는 것은 JPA 를 거치지 않는 문장이기 때문이다. 감사 컬럼을 채워 주는 리스너도 타지 않는다.
     *
     * <p>{@link Modifying} 에 clearAutomatically 를 걸지 않는다. 새 행을 넣을 뿐이라 영속성 컨텍스트가 낡지 않고, 비우면 이 호출 앞뒤로
     * 읽어 둔 방·사용자가 준영속이 되어 지연 로딩이 끊긴다.
     *
     * <p>컬럼 이름을 소문자로 적는다. MySQL 은 컬럼 이름을 대소문자 없이 보지만, 테스트가 쓰는 H2 는 구별한다. 마이그레이션이 CREATED_AT 로
     * 만든 컬럼도 Hibernate 가 만드는 스키마에서는 created_at 이라, 소문자로 적어야 양쪽에서 같은 문장이 선다.
     */
    @Modifying
    @Query(
            nativeQuery = true,
            value =
                    """
            insert ignore into omnibus.room_visits
                (room_visit_id, created_at, updated_at, owner_user_id, visitor_user_id, visited_on)
            values (:visitId, :now, :now, :ownerUserId, :visitorUserId, :visitedOn)
            """)
    int recordVisit(
            @Param("visitId") UUID visitId,
            @Param("now") LocalDateTime now,
            @Param("ownerUserId") UUID ownerUserId,
            @Param("visitorUserId") UUID visitorUserId,
            @Param("visitedOn") LocalDate visitedOn);

    /**
     * 방 주인이 보는 오늘·누적 조회수. 한 번의 조회로 둘 다 센다.
     *
     * <p>행 하나가 「같은 사람 · 같은 날」 한 번이라 DISTINCT 가 필요 없다. 오늘 조회수만 조건부 합으로 갈라 낸다.
     *
     * <p>방문이 하나도 없으면 합계가 비어 나오므로 0 으로 맞춘다. 응답에서 null 이 사라져 클라이언트가 분기를 두지 않아도 된다.
     */
    @Query(
            value =
                    """
            select new umonaz.omnibus.room.projection.RoomVisitCount(
                coalesce(sum(case when visit.visitedOn = :today then 1L else 0L end), 0L),
                count(visit))
            from RoomVisit visit
            where visit.owner.id = :ownerUserId
            """)
    RoomVisitCount countVisits(@Param("ownerUserId") UUID ownerUserId, @Param("today") LocalDate today);
}
