package umonaz.omnibus.room.rdb.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import umonaz.omnibus.basic.rdb.BasicTime;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.utils.KstTime;

/**
 * 방 방문 기록. 「누가 · 누구 방을 · 며칠에」 한 행이다.
 *
 * <p>행 하나가 곧 중복 제거의 단위다. 같은 사람이 같은 날 몇 번 들어와도 한 행만 남으므로, 오늘 조회수는 오늘 날짜 행을 세면 되고 누적 조회수는 전체 행을
 * 세면 된다. 조회할 때 DISTINCT 로 걸러 내지 않아도 되고, 집계 배치도 따로 두지 않는다.
 *
 * <p>중복을 막는 것은 {@code uk_room_visits_daily} 다. 애플리케이션에서 「오늘 기록이 있는지」 보고 저장하면 문을 연달아 두드릴 때 두 요청이
 * 같은 답을 읽어 두 행이 들어간다. 저장은 조건과 삽입이 한 문장인 INSERT IGNORE 로 한다.
 *
 * <p>주인 자신의 방문은 남기지 않는다. 자기 방을 여는 것은 조회가 아니라 편집의 시작이라, 세면 숫자가 사용자 행동과 어긋난다.
 *
 * <p>방 대신 주인 사용자를 가리킨다. 아직 방을 만들지 않은 사용자도 방문될 수 있고, 그때 방 식별자는 비어 있다.
 */
@Entity
@Table(
        name = "room_visits",
        schema = "omnibus",
        uniqueConstraints =
                @UniqueConstraint(
                        name = "uk_room_visits_daily",
                        columnNames = {"owner_user_id", "visitor_user_id", "visited_on"}))
@AllArgsConstructor(access = AccessLevel.PUBLIC)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode(of = "id", callSuper = false)
@Builder(toBuilder = true)
@Getter
@BatchSize(size = 10)
public class RoomVisit extends BasicTime {

    /** 조회수를 세는 하루의 기준. 앱이 「Today」로 표시하는 날과 같아야 한다. 노크의 무료 1회 초기화와도 같은 기준이다. */
    public static final ZoneId VISIT_ZONE = KstTime.ZONE;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "room_visit_id")
    private UUID id;

    /** 방 주인. 조회수를 보는 쪽이다. */
    @ManyToOne(fetch = FetchType.LAZY)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "owner_user_id", referencedColumnName = "id", nullable = false)
    private Users owner;

    /** 들어온 사람. 주인과 같을 수 없다. */
    @ManyToOne(fetch = FetchType.LAZY)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "visitor_user_id", referencedColumnName = "id", nullable = false)
    private Users visitor;

    /** 들어온 날(KST). 같은 사람이 같은 날 다시 들어와도 이 행 하나로 끝난다. */
    @Column(name = "visited_on", nullable = false)
    private LocalDate visitedOn;
}
