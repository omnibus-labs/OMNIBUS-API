package umonaz.omnibus.door.repository;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import umonaz.omnibus.door.domain.model.Door;

public interface DoorRepository extends JpaRepository<Door, UUID> {

    Boolean existsByUserId(final UUID id);

    /**
     * 무료 지우개 잔량을 1 줄이고, 실제로 줄인 행 수를 돌려준다.
     *
     * <p>잔량 확인과 차감을 한 문장에 둔 것은 지우개 모드 진입이 사용자 조작으로 연달아 일어날 수 있기 때문이다. 조회 후 엔티티를 고쳐
     * 저장하면 두 요청이 같은 값을 읽어 한 번만 깎이고, 잔량이 1 일 때 두 번 들어갈 수 있게 된다. 조건과 갱신이 같은 잠금 안에서
     * 평가되는 UPDATE 한 문장이면 뒤늦게 온 요청은 0 행으로 끝난다.
     *
     * <p>반환값 0 은 잔량이 없다는 뜻이다. 호출 전에 문을 조회해 두므로 문이 없어서 0 이 나오는 경우는 없다.
     */
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(
            value =
                    """
        update Door door
        set door.eraserCount = door.eraserCount - 1
        where door.id = :doorId
          and door.eraserCount > 0
        """)
    int decreaseEraserCount(UUID doorId);

    /**
     * 문 하나의 무료 지우개 잔량만 읽는다.
     *
     * <p>차감 응답이 내려야 하는 값은 잔량 하나인데 {@link #findWithDetailsById} 는 장식 그래프를 통째로 읽는다. 차감 직후 확정된 값을 확인하는
     * 자리라 컬럼 하나만 가져온다.
     */
    @Query("select door.eraserCount from Door door where door.id = :doorId")
    Optional<Integer> findEraserCountById(UUID doorId);

    /**
     * 문 단건 조회. 응답에 실리는 주인·장식·프로필 이미지를 함께 읽는다.
     *
     * <p>주인의 프로필 이미지(user.image)까지 읽는 것은 응답을 트랜잭션 밖에서 만들기 때문이다.
     * {@code DoorResponse} 는 컨트롤러에서 조립되는데 {@code open-in-view} 가 꺼져 있어 그 시점엔 세션이 이미 닫혀 있다.
     * 프로필을 등록하지 않은 사용자는 필드가 null 이라 그냥 지나가고 등록한 사용자만 터지므로, 빠져 있어도 한동안 드러나지 않는다.
     *
     * <p>{@code users.image_id} 가 asset 기본키를 가리키는 단일 참조라 조인 하나가 늘 뿐이고, 이미 함께 읽는 문 장식보다 가볍다.
     *
     * <p>포스트잇도 함께 읽는다. {@code DoorResponse.ofMy} 가 {@code door.getPostits()} 를 순회하는데, 이 조회는
     * 꾸미기 저장 직후 PATCH 응답을 만들려고 다시 읽는 자리다. 빠져 있으면 포스트잇이 하나라도 붙은 문에서만 500 이 나고,
     * 저장은 이미 커밋된 뒤라 사용자에게는 「저장 실패」로 보이는데 새로고침하면 반영되어 있다. 조회(GET /api/mydoor)는
     * {@code UserRepository#findWithDetailsById} 로 들어와 이미 포스트잇을 함께 읽으므로, 같은 응답을 만드는 두 경로가
     * 갈려 있던 것이 원인이다.
     *
     * <p>이름을 {@code findById} 로 두면 안 된다. {@code findById} 는 {@code SimpleJpaRepository} 가
     * {@code EntityManager.find(type, id, hints)} 로 처리하는데, 엔티티가 이미 영속성 컨텍스트에 있으면 JPA 규약상 그 인스턴스를
     * 그대로 돌려주고 그래프는 적용되지 않는다. 저장 직후 다시 읽는 자리(PATCH 응답)가 정확히 그 상황이라, 그래프를 붙여 놓고도
     * 지연 로딩 상태 그대로 컨트롤러까지 나가 500 이 났다. 파생 쿼리는 JPQL 을 실제로 실행하므로 이미 관리 중인 엔티티라도
     * 연관이 초기화된다.
     */
    @EntityGraph(
            attributePaths = {
                "user",
                "user.image",
                "doodleImage",
                "postits",
                "currentDoorDecoration",
                "currentDoorDecoration.paint",
                "currentDoorDecoration.paint.image",
                "currentDoorDecoration.handle",
                "currentDoorDecoration.handle.image",
                "currentDoorDecoration.handle.variants",
                "currentDoorDecoration.handle.variants.image",
                "currentDoorDecoration.signs",
                "currentDoorDecoration.signs.sign",
                "currentDoorDecoration.signs.sign.image"
            })
    Optional<Door> findWithDetailsById(final UUID id);

    /**
     * 사용자 기준 문 조회. 함께 읽는 범위는 {@link #findWithDetailsById} 와 같다.
     *
     * <p>피드가 문 주인 정보를 이 조회로 가져오므로 프로필 이미지가 빠지면 프로필을 등록한 사용자의 문에서만 500 이 난다.
     * 한쪽 그래프를 고치면 다른 쪽도 함께 봐야 한다.
     */
    @EntityGraph(
            attributePaths = {
                "user",
                "user.image",
                "doodleImage",
                "postits",
                "currentDoorDecoration",
                "currentDoorDecoration.paint",
                "currentDoorDecoration.paint.image",
                "currentDoorDecoration.handle",
                "currentDoorDecoration.handle.image",
                "currentDoorDecoration.handle.variants",
                "currentDoorDecoration.handle.variants.image",
                "currentDoorDecoration.signs",
                "currentDoorDecoration.signs.sign",
                "currentDoorDecoration.signs.sign.image"
            })
    Optional<Door> findByUserId(final UUID userId);

    /**
     * 이 자산을 낙서 PNG 로 쓰고 있는 문이 있는지.
     *
     * <p>자산 회수({@code ReleaseAssetService})가 「아직 쓰이는지」를 물을 때 보는 자리 중 하나다. 문이
     * 참조처로 빠져 있으면, 같은 이미지를 프로필에서 떼어 낸 순간 문에 붙은 낙서 파일까지 함께 지워진다.
     */
    boolean existsByDoodleImage_Id(final UUID assetId);
}
