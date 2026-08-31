package umonaz.omnibus.door.repository;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import umonaz.omnibus.door.domain.model.Door;

public interface DoorRepository extends JpaRepository<Door, UUID> {

    Boolean existsByUserId(final UUID id);

    /**
     * 문 단건 조회. 응답에 실리는 주인·장식·프로필 이미지를 함께 읽는다.
     *
     * <p>주인의 프로필 이미지(user.image)까지 읽는 것은 응답을 트랜잭션 밖에서 만들기 때문이다.
     * {@code DoorResponse} 는 컨트롤러에서 조립되는데 {@code open-in-view} 가 꺼져 있어 그 시점엔 세션이 이미 닫혀 있다.
     * 프로필을 등록하지 않은 사용자는 필드가 null 이라 그냥 지나가고 등록한 사용자만 터지므로, 빠져 있어도 한동안 드러나지 않는다.
     *
     * <p>{@code users.image_id} 가 asset 기본키를 가리키는 단일 참조라 조인 하나가 늘 뿐이고, 이미 함께 읽는 문 장식보다 가볍다.
     */
    @EntityGraph(
            attributePaths = {
                "user",
                "user.image",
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
    @Override
    Optional<Door> findById(UUID id);

    /**
     * 사용자 기준 문 조회. 함께 읽는 범위는 {@link #findById} 와 같다.
     *
     * <p>피드가 문 주인 정보를 이 조회로 가져오므로 프로필 이미지가 빠지면 프로필을 등록한 사용자의 문에서만 500 이 난다.
     * 한쪽 그래프를 고치면 다른 쪽도 함께 봐야 한다.
     */
    @EntityGraph(
            attributePaths = {
                "user",
                "user.image",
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
}
