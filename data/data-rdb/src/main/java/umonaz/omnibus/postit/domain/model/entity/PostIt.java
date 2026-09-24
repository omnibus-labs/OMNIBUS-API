package umonaz.omnibus.postit.domain.model.entity;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.BatchSize;
import umonaz.omnibus.basic.rdb.BasicTime;
import umonaz.omnibus.door.domain.model.Door;
import umonaz.omnibus.postit.domain.converter.ColorConverter;
import umonaz.omnibus.postit.domain.converter.StatusConverter;
import umonaz.omnibus.postit.domain.model.constant.Color;
import umonaz.omnibus.postit.domain.model.constant.Status;
import umonaz.omnibus.postit.domain.model.vo.HiddenRange;
import umonaz.omnibus.postit.domain.model.vo.Position;
import umonaz.omnibus.users.domain.model.entity.Users;

@Entity
@Table(name = "postIt", schema = "omnibus")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PUBLIC)
@BatchSize(size = 20)
@Builder
@Getter
public class PostIt extends BasicTime {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "postit_id")
    private UUID id;

    @Setter
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_door_id", referencedColumnName = "door_id", nullable = false)
    private Door ownerDoor;

    @Setter
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "author_user_id", referencedColumnName = "id", nullable = false)
    private Users authorUser;

    /**
     * 포스트잇 내용 (최대 200자)
     */
    @Setter
    private String message;

    /**
     * 포스트잇 색상 이름
     */
    @Setter
    @Enumerated(EnumType.STRING)
    @Convert(converter = ColorConverter.class)
    private Color color;

    /**
     * 포스트잇 활성화 상태
     */
    @Enumerated(EnumType.STRING)
    @Convert(converter = StatusConverter.class)
    @Column(name = "status", nullable = false, columnDefinition = "VARCHAR(255) DEFAULT 'ACTIVE'")
    @Builder.Default
    private Status status = Status.ACTIVE;

    /**
     * 공개 범위 (true = 전체 공개, false = 문 주인에게만 공개).
     *
     * <p>생성 시에는 {@code RegisterPostItUseCase} 가 false 요청에 대해 인연 여부·유료 권한을 검증한다.
     * 조회 시에는 {@code PostItRepository} 의 조회자 기준 필터가 false 인 포스트잇을 문 주인과 작성자에게만 노출한다.
     */
    @Setter
    @Column(name = "visible_to_public", nullable = false, columnDefinition = "BOOLEAN DEFAULT TRUE")
    @Builder.Default
    private Boolean visibleToPublic = true;

    /**
     * 상대 좌표
     */
    @Embedded
    @Setter
    private Position position;

    @Setter
    @Builder.Default
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
            name = "postit_hidden_range",
            schema = "omnibus",
            joinColumns = @JoinColumn(name = "postit_id", referencedColumnName = "postit_id", nullable = false))
    private List<HiddenRange> hiddenRanges = new ArrayList<>();

    /**
     * 이 포스트잇을 쓴 사람인지.
     *
     * <p>수정 요청에서 역할을 가른다. 「문 주인이거나 작성자」로 이미 걸러 읽은 포스트잇이라면, 작성자가
     * 아니라는 것은 곧 문 주인이라는 뜻이다. 문 주인 판별에 ownerDoor.user 를 타지 않는 이유는
     * {@code PostItRepository#findVisibleById} 의 설명과 같다 — 역방향(mappedBy) 경로가 문에 연결된
     * 사용자가 없을 때 결과를 통째로 지운다.
     */
    public boolean isAuthoredBy(final UUID userId) {
        return Objects.nonNull(this.authorUser) && Objects.nonNull(userId) && userId.equals(this.authorUser.getId());
    }

    /**
     * 문 위에서의 자리를 옮긴다. 문 주인만 부를 수 있는 변경이다.
     *
     * <p>위치만 바꾸고 다른 값은 건드리지 않는다. 일반 수정 경로(PostItMapper.patchMap)를 쓰지 않는 것은
     * 그쪽이 요청에 담긴 다른 필드까지 함께 반영하기 때문이다. 문 주인 요청에는 위치 말고 아무것도 없어야
     * 한다는 규칙을 여기서 형태로 못 박는다.
     */
    public PostIt moveTo(final Position position) {
        this.position = position;
        return this;
    }

    /**
     * 문 표면에 붙어 있는 포스트잇인지. 보관함으로 옮긴 것은 아니다.
     *
     * <p>문을 그리는 응답({@code DoorResponse.ofMy})이 이 값으로 거른다. 상태를 바깥에서
     * {@code getStatus() == Status.ACTIVE} 로 비교하면 「문에 붙어 있다」의 기준이 응답마다 흩어지고,
     * 상태가 하나 늘었을 때 어디를 고쳐야 하는지가 드러나지 않는다.
     */
    public boolean isOnDoor() {
        return Status.ACTIVE.equals(this.status);
    }

    public PostIt archive() {
        this.status = Status.ARCHIVED;
        return this;
    }

    public PostIt unarchive() {
        this.status = Status.ACTIVE;
        return this;
    }

    public PostIt assignHiddenRanges(final List<HiddenRange> hiddenRanges) {
        this.hiddenRanges = hiddenRanges;
        return this;
    }

    public PostIt assignAuthorUser(final Users authorUser) {
        this.authorUser = authorUser;
        return this;
    }

    public PostIt assignOwnerUser(final Users ownerUser) {
        ownerUser.getDoor().setRelationShip(this);
        return this;
    }
}
