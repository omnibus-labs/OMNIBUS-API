package umonaz.omnibus.door.domain.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.util.*;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.BatchSize;
import umonaz.omnibus.basic.rdb.BasicTime;
import umonaz.omnibus.doodle.domain.model.entity.Doodles;
import umonaz.omnibus.postit.domain.model.entity.PostIt;
import umonaz.omnibus.users.domain.model.entity.Users;

@Entity
@Table(name = "door", schema = "omnibus")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PUBLIC)
@EqualsAndHashCode(of = "id", callSuper = false)
@Builder(toBuilder = true)
@Getter
@BatchSize(size = 10)
/**
 * 문 엔티티
 */
public class Door extends BasicTime {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "door_id")
    private UUID id;

    // 양방향
    @Setter(AccessLevel.PUBLIC)
    @OneToOne(fetch = FetchType.LAZY, mappedBy = "door")
    private Users user;

    // 양방향
    @OneToMany(fetch = FetchType.LAZY, mappedBy = "ownerDoor", cascade = CascadeType.ALL)
    @Builder.Default
    @BatchSize(size = 20)
    private Set<PostIt> postits = new HashSet<>();

    // 양방향
    @OneToMany(fetch = FetchType.LAZY, mappedBy = "ownerDoor", cascade = CascadeType.ALL)
    @Builder.Default
    @BatchSize(size = 20)
    private Set<Doodles> doodles = new HashSet<>();

    // decoration
    @OneToOne(mappedBy = "door", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private CurrentDoorDecoration currentDoorDecoration;

    /**
     * 계정 하나에 지급하는 무료 지우개 횟수.
     *
     * <p>문을 새로 만들 때의 초기값이자 꾸미기 카탈로그가 「무료 N회」로 안내하는 값이다. 두 곳이 갈리면 안내와 실제 지급량이
     * 어긋나므로 상수 하나만 본다.
     */
    public static final int FREE_ERASER_ALLOWANCE = 3;

    /**
     * 남은 무료 지우개 횟수. 유료 보유분은 세지 않는다.
     *
     * <p>차감은 이 필드를 직접 고치지 않고 조건부 UPDATE 한 문장으로 처리한다. 읽고-빼고-저장하면 지우개 모드에 동시에 두 번
     * 들어갈 때 같은 값을 두 번 읽어 한 번만 깎인다.
     */
    @Column(name = "eraser_count", nullable = false, columnDefinition = "INTEGER DEFAULT 3")
    @Builder.Default
    private Integer eraserCount = FREE_ERASER_ALLOWANCE;

    public Door setRelationShip(final PostIt postIt) {
        this.postits.add(postIt);
        postIt.setOwnerDoor(this);
        return this;
    }

    public Door setRelationShip(final Doodles doodle) {
        this.doodles.add(doodle);
        doodle.setOwnerDoor(this);
        return this;
    }

    public Door setRelationShip(final List<Doodles> doodles) {
        this.doodles.addAll(doodles);
        doodles.forEach(doodle -> doodle.setOwnerDoor(this));
        return this;
    }

    public Door setRelationShip(final CurrentDoorDecoration currentDoorDecoration) {
        this.currentDoorDecoration = currentDoorDecoration;
        this.currentDoorDecoration.setDoor(this);
        return this;
    }
}
