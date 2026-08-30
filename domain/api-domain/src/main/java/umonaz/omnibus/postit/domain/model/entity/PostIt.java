package umonaz.omnibus.postit.domain.model.entity;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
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
