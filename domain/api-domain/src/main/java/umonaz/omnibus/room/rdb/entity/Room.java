package umonaz.omnibus.room.rdb.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.BatchSize;
import umonaz.omnibus.basic.rdb.BasicTime;
import umonaz.omnibus.room.rdb.core.constant.VisitPermission;
import umonaz.omnibus.room.rdb.entity.current.CurrentInterior;
import umonaz.omnibus.users.domain.model.entity.Users;

@Entity
@Table(name = "room", schema = "omnibus")
@AllArgsConstructor(access = AccessLevel.PUBLIC)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode(of = "id", callSuper = false)
@Builder
@Getter
@BatchSize(size = 10)
/**
 * 방 엔티티
 */
public class Room extends BasicTime {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "room_id")
    private UUID id;

    @Setter(AccessLevel.PUBLIC)
    @OneToOne(fetch = FetchType.LAZY, mappedBy = "room")
    private Users user;

    @OneToOne(mappedBy = "room", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @Setter(AccessLevel.PUBLIC)
    private CurrentInterior currentInterior;

    /**
     * 방문 권한. 값이 없던 시절의 방은 마이그레이션이 「모두 개방」으로 채우므로 기존 동작이 그대로다.
     *
     * <p>기본값을 필드 초기화로 두어 {@link #empty()} 로 새로 만드는 방과 빌더로 만드는 방이 같은 값을 갖는다.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "visit_permission", nullable = false)
    @Builder.Default
    private VisitPermission visitPermission = VisitPermission.OPEN_TO_ALL;

    /** 방문 권한을 교체한다. */
    public void changeVisitPermission(final VisitPermission visitPermission) {
        this.visitPermission = visitPermission;
    }

    public static Room empty() {
        return new Room().relationShip();
    }

    private Room relationShip() {
        CurrentInterior currentInterior = CurrentInterior.builder().room(this).build();

        this.currentInterior = currentInterior;
        return this;
    }
}
