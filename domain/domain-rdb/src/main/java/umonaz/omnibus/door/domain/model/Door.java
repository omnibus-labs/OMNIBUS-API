package umonaz.omnibus.door.domain.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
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
import umonaz.omnibus.asset.domain.model.Asset;
import umonaz.omnibus.basic.rdb.BasicTime;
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

    // decoration
    @OneToOne(mappedBy = "door", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private CurrentDoorDecoration currentDoorDecoration;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "doodle_image_asset_id")
    private Asset doodleImage;

    public static final int FREE_ERASER_ALLOWANCE = 3;

    @Column(name = "eraser_count", nullable = false, columnDefinition = "INTEGER DEFAULT 3")
    @Builder.Default
    private Integer eraserCount = FREE_ERASER_ALLOWANCE;

    public Door setRelationShip(final PostIt postIt) {
        this.postits.add(postIt);
        postIt.setOwnerDoor(this);
        return this;
    }

    public Asset changeDoodleImage(final Asset doodleImage) {
        final Asset previous = this.doodleImage;
        this.doodleImage = doodleImage;
        return previous;
    }

    public Door setRelationShip(final CurrentDoorDecoration currentDoorDecoration) {
        this.currentDoorDecoration = currentDoorDecoration;
        this.currentDoorDecoration.setDoor(this);
        return this;
    }
}
