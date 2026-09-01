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
     * 이 문의 낙서 PNG 한 장. 낙서가 없으면 null 이다.
     *
     * <p>피드에서 남이 그린 것과 문 주인이 지운 것이 같은 한 장에 합성되어 올라온다. 작성자별·레이어별로
     * 나누어 두지 않는 것은 지우개가 픽셀 단위로 지우기 때문이다. 지우개가 지나간 자리는 누가 그렸든
     * 겹쳐 있든 함께 사라지므로, 나누어 두면 어느 조각을 얼마나 지웠는지를 서버가 추적해야 한다.
     *
     * <p>URL 을 문에 복제하지 않고 asset 을 가리킨다. 파일 교체·회수·사용 용량 집계가 모두 asset
     * 쪽에 있어, URL 만 들고 있으면 자산이 회수된 뒤에도 문이 깨진 이미지를 가리킨다.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "doodle_image_asset_id")
    private Asset doodleImage;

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

    /**
     * 낙서 PNG 를 새 자산으로 바꾸고, 떼어 낸 이전 자산을 돌려준다.
     *
     * <p>이전 자산을 반환값으로 넘기는 것은 회수 판단을 호출부가 하도록 두기 위해서다. 여기서 함께
     * 지우면 트랜잭션이 롤백됐을 때 파일만 사라지고, 회수해도 되는 자산인지(참조가 더 남았는지)를
     * 엔티티가 알 방법도 없다.
     *
     * <p>{@code null} 을 넣으면 낙서를 지우는 뜻이다. 전체 삭제와 교체가 같은 자리를 지나가므로
     * 이전 자산을 놓칠 경로가 생기지 않는다.
     */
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
