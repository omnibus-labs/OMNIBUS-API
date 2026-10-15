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

/**
 * 문에 붙은 전단지 한 장.
 *
 * <p>문 주인이 12시간 동안 접속하지 않을 때마다 배치가 한 장씩 만든다. 이미지와 좌표는 만들 때 정해지고
 * 지워질 때까지 바뀌지 않는다. MyDoor 와 Feed 가 같은 값을 받아 같은 자리에 그린다.
 *
 * <p>같은 이미지가 한 문에 여러 장 붙을 수 있다. 카탈로그의 {@link AdImage} 한 종이 여러 인스턴스로 붙는다.
 *
 * <p>삭제는 {@link DoorAdStatus#DELETED} 로 표시할 뿐 행을 지우지 않는다. 「누가 언제 지웠는지」는 보상형
 * 광고 정산과 통계의 근거이고, 부착 배치가 「이 문에 마지막으로 붙인 시각」을 지워진 전단지까지 포함해 읽기
 * 때문이다. 행이 사라지면 삭제 직후에 밀린 주기가 한꺼번에 다시 붙는다.
 */
@Entity
@Table(name = "door_ad", schema = "omnibus")
@AllArgsConstructor(access = AccessLevel.PUBLIC)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode(of = "id", callSuper = false)
@Getter
@BatchSize(size = 20)
@Builder(toBuilder = true)
public class DoorAd extends BasicTime {

    /** 문 하나에 동시에 붙을 수 있는 전단지 수의 상한. */
    public static final int MAX_ACTIVE_PER_DOOR = 15;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "door_ad_id")
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "door_id", referencedColumnName = "door_id", nullable = false)
    private Door door;

    /**
     * 붙일 당시의 문 주인.
     *
     * <p>door 로 따라갈 수 있는 값이지만 그대로 적어 둔다. 삭제 이력은 그 시점의 사실이어야 하므로 나중에
     * 문 주인이 바뀌어도 흔들리면 안 된다.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "door_owner_user_id", referencedColumnName = "id", nullable = false)
    private Users doorOwner;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "ad_image_id", referencedColumnName = "ad_image_id", nullable = false)
    private AdImage adImage;

    /** 문 영역 기준 상대 좌표. 전단지 좌상단 모서리를 가리킨다. */
    @Embedded
    private AdPosition position;

    @Column(name = "attached_at", nullable = false)
    private LocalDateTime attachedAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private DoorAdStatus status = DoorAdStatus.ACTIVE;

    /** 지운 사람. 문 주인일 수도, 피드에서 본 방문자일 수도 있다. */
    @ManyToOne(fetch = FetchType.LAZY)
    @OnDelete(action = OnDeleteAction.SET_NULL)
    @JoinColumn(name = "deleted_by_user_id", referencedColumnName = "id")
    private Users deletedBy;

    /** 어느 화면에서 지웠는지. 클라이언트가 보내지 않으면 비어 있다. */
    @Enumerated(EnumType.STRING)
    @Column(name = "delete_source", length = 20)
    private DeleteSource deleteSource;

    public boolean isActive() {
        return DoorAdStatus.ACTIVE.equals(this.status);
    }

    /**
     * 전단지를 지운다. 행은 남기고 목록에서만 뺀다.
     *
     * <p>이미 지워진 전단지를 다시 지우면 {@link DoorAdAlreadyDeletedException} 이다. 조용히 통과시키면 먼저
     * 지운 사람의 이력이 나중 요청으로 덮여, 보상형 광고를 실제로 본 사람이 기록에서 사라진다.
     *
     * <p>삭제 시각은 {@code BasicTime.deletedAt} 에 적는다. 이 엔티티에서는 형태만 맞춰 둔 컬럼이 아니라
     * 실제 삭제 시각으로 쓴다.
     */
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

    /** 삭제 시각. 아직 붙어 있으면 비어 있다. */
    public LocalDateTime deletedAtValue() {
        return getDeletedAt() == null ? null : getDeletedAt().toLocalDateTime();
    }

    /** 지운 사람이 문 주인 본인인지. 「전단지 사라짐」 알림을 자기 자신에게 보내지 않으려고 본다. */
    public boolean isDeletedByOwner() {
        return deletedBy != null && doorOwner != null && deletedBy.getId().equals(doorOwner.getId());
    }
}
