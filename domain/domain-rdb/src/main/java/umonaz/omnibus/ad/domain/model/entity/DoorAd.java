package umonaz.omnibus.ad.domain.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.sql.Timestamp;
import java.time.LocalDateTime;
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
import umonaz.omnibus.ad.domain.model.constant.DeleteSource;
import umonaz.omnibus.ad.domain.model.constant.DoorAdStatus;
import umonaz.omnibus.ad.domain.model.vo.AdPosition;
import umonaz.omnibus.ad.exception.DoorAdAlreadyDeletedException;
import umonaz.omnibus.basic.rdb.BasicTime;
import umonaz.omnibus.door.domain.model.Door;
import umonaz.omnibus.users.domain.model.entity.Users;

@Entity
@Table(name = "door_ad", schema = "omnibus")
@AllArgsConstructor(access = AccessLevel.PUBLIC)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode(of = "id", callSuper = false)
@Getter
@BatchSize(size = 20)
@Builder(toBuilder = true)
public class DoorAd extends BasicTime {

    public static final int MAX_ACTIVE_PER_DOOR = 15;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "door_ad_id")
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "door_id", referencedColumnName = "door_id", nullable = false)
    private Door door;

    @ManyToOne(fetch = FetchType.LAZY)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "door_owner_user_id", referencedColumnName = "id", nullable = false)
    private Users doorOwner;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "ad_image_id", referencedColumnName = "ad_image_id", nullable = false)
    private AdImage adImage;

    @Embedded
    private AdPosition position;

    @Column(name = "attached_at", nullable = false)
    private LocalDateTime attachedAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private DoorAdStatus status = DoorAdStatus.ACTIVE;

    @ManyToOne(fetch = FetchType.LAZY)
    @OnDelete(action = OnDeleteAction.SET_NULL)
    @JoinColumn(name = "deleted_by_user_id", referencedColumnName = "id")
    private Users deletedBy;

    @Enumerated(EnumType.STRING)
    @Column(name = "delete_source", length = 20)
    private DeleteSource deleteSource;

    public boolean isActive() {
        return DoorAdStatus.ACTIVE.equals(this.status);
    }

    public DoorAd delete(final Users deletedBy, final DeleteSource deleteSource, final LocalDateTime deletedAt) {
        if (!isActive()) {
            throw new DoorAdAlreadyDeletedException();
        }
        this.status = DoorAdStatus.DELETED;
        this.deletedBy = deletedBy;
        this.deleteSource = deleteSource;
        this.setDeletedAt(Timestamp.valueOf(deletedAt));
        return this;
    }

    public LocalDateTime deletedAtValue() {
        return getDeletedAt() == null ? null : getDeletedAt().toLocalDateTime();
    }

    public boolean isDeletedByOwner() {
        return deletedBy != null && doorOwner != null && deletedBy.getId().equals(doorOwner.getId());
    }
}
