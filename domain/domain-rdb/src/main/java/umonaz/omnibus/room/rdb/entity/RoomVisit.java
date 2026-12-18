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

    public static final ZoneId VISIT_ZONE = KstTime.ZONE;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "room_visit_id")
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "owner_user_id", referencedColumnName = "id", nullable = false)
    private Users owner;

    @ManyToOne(fetch = FetchType.LAZY)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "visitor_user_id", referencedColumnName = "id", nullable = false)
    private Users visitor;

    @Column(name = "visited_on", nullable = false)
    private LocalDate visitedOn;
}
