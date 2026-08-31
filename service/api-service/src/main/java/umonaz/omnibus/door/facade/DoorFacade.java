package umonaz.omnibus.door.facade;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;
import umonaz.omnibus.decoration.domain.model.Handle;
import umonaz.omnibus.decoration.domain.model.Paint;
import umonaz.omnibus.decoration.domain.model.Sign;
import umonaz.omnibus.decoration.service.DoorDecorationService;
import umonaz.omnibus.door.DoorService;
import umonaz.omnibus.door.domain.command.DoorCommand;
import umonaz.omnibus.door.domain.command.PageCommand;
import umonaz.omnibus.door.domain.command.param.CurrentSignParam;
import umonaz.omnibus.door.domain.model.CurrentDoorDecoration;
import umonaz.omnibus.door.domain.model.CurrentSign;
import umonaz.omnibus.door.domain.model.Door;
import umonaz.omnibus.door.domain.model.constant.EraserSource;
import umonaz.omnibus.door.domain.model.vo.CurrentSignSetting;
import umonaz.omnibus.door.exception.DoorNotCreatedException;
import umonaz.omnibus.relation.port.out.RelationLoader;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.facade.UserFacade;

@Component
@RequiredArgsConstructor
public class DoorFacade {

    private final DoorDecorationService doorDecorationService;

    private final DoorService doorService;

    private final UserFacade userService;

    private final RelationLoader relationLoader;

    // 유저 정보를 찾아서 개인 문을 조회
    // 문이 존재하지 않으면 새로 생성
    public Door findMyDoorOrDefault(final String userId) {
        // 유저 검증
        Users user = userService.findUser(userId);

        if (Objects.isNull(user.getDoor())) {
            return createDoor(DoorCommand.toDefault(), user);
        } else {
            return user.getDoor();
        }
    }

    public Page<Door> findDoors(PageCommand doorPage) {
        return doorService.findDoors(doorPage);
    }

    // 유저 정보를 찾아서 개인 문을 패치
    // 문이 존재하지 않으면 새로 생성
    public Door patchMyDoor(DoorCommand doorRequest, String userId) {
        // 문 조회
        Users user = userService.findUser(userId);
        if (Objects.isNull(user.getDoor())) {
            throw new DoorNotCreatedException();
        }
        return patchDoor(user.getDoor(), doorRequest);
    }

    /**
     * 로그인 사용자의 지우개 1회 사용을 확정하고 남은 무료 잔량을 돌려준다.
     *
     * <p>차감 대상은 언제나 로그인 사용자 본인의 문이다. 문 id 를 요청으로 받지 않으므로 남의 문을 지목할 수 없고, 소유자 검증이 따로
     * 필요하지 않다.
     *
     * <p>문이 없으면 {@link #findMyDoorOrDefault} 가 만들어 준다. 조회(GET /api/mydoor)와 같은 규칙이라, 문을 아직 만들지 않은
     * 사용자가 잔량을 보고 지우개를 골랐는데 차감만 실패하는 일이 없다.
     *
     * <p>재원을 switch 로 가르는 것은 유료 지우개가 붙을 때를 위해서다. 유료는 잔량이 다른 곳에 있어 차감 경로가 갈리는데, 상수를
     * 늘리면 여기서 컴파일이 깨져 빠뜨릴 수 없다.
     */
    public Integer useEraser(final String userId, final EraserSource source) {
        final Door door = findMyDoorOrDefault(userId);
        return switch (source) {
            case FREE -> doorService.useFreeEraser(door.getId());
        };
    }

    public Door findDoor(final String doorId) {
        return doorService.findDoor(doorId);
    }

    public Door findDoorForUser(final String userId) {
        return doorService.findDoorForUser(userId);
    }

    /**
     * 뷰어와 문 주인이 인연(양방향 수락 완료)인지 여부.
     *
     * <p>문 응답의 {@code isInyeon} 은 문에 저장된 값이 아니라 보는 사람에 따라 달라진다. 앱이 이 값으로 「인연 추가」 버튼을 가리므로,
     * 문에 붙은 값을 그대로 내리면 이미 인연인 상대에게도 버튼이 뜬다.
     *
     * <p>신청 대기(pending)는 false 다. 아직 맺어지지 않은 관계라 「인연 추가」를 눌러 볼 여지가 남아 있다.
     *
     * <p>내 문을 볼 때도 false 다. 자기 자신은 인연 목록에 없고, true 로 내리면 내 문에서만 버튼이 사라진다.
     */
    public boolean isInyeonWith(final UUID viewerUserId, final UUID targetUserId) {
        return !viewerUserId.equals(targetUserId) && relationLoader.existsAcceptedBetween(viewerUserId, targetUserId);
    }

    /**
     * 목록에 실린 문들 중 뷰어와 인연인 주인들의 id.
     *
     * <p>문마다 {@link #isInyeonWith} 를 부르면 페이지 크기만큼 쿼리가 늘어난다. 페이지에 실린 주인들을 후보로 묶어 한 번에 묻는다.
     */
    public Set<UUID> findInyeonOwnerIds(final UUID viewerUserId, final Page<Door> doors) {
        return relationLoader.loadAcceptedPartnerIds(
                viewerUserId, doors.stream().map(door -> door.getUser().getId()).toList());
    }

    public List<Door> findDoors() {
        return doorService.findDoors();
    }

    public Door createDoor(DoorCommand doorRequest, Users user) {
        Door door = Door.builder().user(user).build();

        CurrentDoorDecoration currentDoorDecoration =
                CurrentDoorDecoration.builder().door(door).build();

        userService.updateUser(user.setRelationShip(door, currentDoorDecoration));
        return user.getDoor();
    }

    public Door patchDoor(Door door, DoorCommand doorRequest) {
        CurrentDoorDecoration currentDoorDecoration = door.getCurrentDoorDecoration();

        if (doorRequest.existsCurrentHandle()) {
            Handle handle = doorDecorationService.findDoorDecoration(
                    doorRequest.currentHandleParam().handleId(), Handle.class);

            currentDoorDecoration = currentDoorDecoration.toBuilder()
                    .handle(handle)
                    .currentHandleSettings(doorRequest.currentHandleParam().toEntity(handle))
                    .build();
        }

        if (doorRequest.existsCurrentPaint()) {
            Paint paint = doorDecorationService.findDoorDecoration(
                    doorRequest.currentPaintParam().paintId(), Paint.class);

            currentDoorDecoration = currentDoorDecoration.toBuilder()
                    .paint(paint)
                    .currentPaintSettings(doorRequest.currentPaintParam().toEntity(paint))
                    .build();
        }

        if (doorRequest.existsCurrentSignRequest()) {

            List<CurrentSign> currentSigns = findCurrentSigns(doorRequest.currentSignParam(), currentDoorDecoration);

            currentDoorDecoration =
                    currentDoorDecoration.toBuilder().signs(currentSigns).build();
        }

        return doorService.updateDoor(door.setRelationShip(currentDoorDecoration));
    }

    public List<CurrentSign> findCurrentSigns(
            final Set<CurrentSignParam> currentSignRequests, final CurrentDoorDecoration currentDoorDecoration) {
        Map<UUID, CurrentSignSetting> currentSigns = currentSignRequests.stream()
                .collect(Collectors.toMap(
                        currentSignRequest -> UUID.fromString(currentSignRequest.signId()),
                        CurrentSignParam::toEntity));

        List<Sign> findSigns = doorDecorationService.findDoorDecorations(
                currentSignRequests.stream().map(CurrentSignParam::signId).collect(Collectors.toList()), Sign.class);

        return findSigns.stream()
                .map(findSign -> CurrentSign.of(findSign, currentDoorDecoration, currentSigns.get(findSign.getId())))
                .collect(Collectors.toList());
    }
}
