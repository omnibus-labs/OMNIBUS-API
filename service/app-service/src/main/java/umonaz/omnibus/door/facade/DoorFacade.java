package umonaz.omnibus.door.facade;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import umonaz.omnibus.ad.domain.model.constant.RewardPurchaseType;
import umonaz.omnibus.ad.validator.RewardedAdVerificationGuard;
import umonaz.omnibus.decoration.domain.model.Handle;
import umonaz.omnibus.decoration.domain.model.Paint;
import umonaz.omnibus.decoration.domain.model.Sign;
import umonaz.omnibus.decoration.service.DoorDecorationService;
import umonaz.omnibus.door.DoorService;
import umonaz.omnibus.door.domain.command.DoorCommand;
import umonaz.omnibus.door.domain.command.PageCommand;
import umonaz.omnibus.door.domain.command.param.CurrentHandleParam;
import umonaz.omnibus.door.domain.command.param.CurrentPaintParam;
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

    private final RewardedAdVerificationGuard rewardedAdVerificationGuard;

    private static final String DEFAULT_HANDLE_NAME = "클래식 손잡이";

    private static final String DEFAULT_PAINT_NAME = "퍼플 도어";

    // 유저 정보를 찾아서 개인 문을 조회 문이 존재하지 않으면 새로 생성
    public Door findMyDoorOrDefault(final String userId) {
        // 유저 검증
        Users user = userService.findUser(userId);

        if (Objects.isNull(user.getDoor())) {
            return createDoor(defaultDecorationCommand(), user);
        } else {
            return user.getDoor();
        }
    }

    private DoorCommand defaultDecorationCommand() {
        return DoorCommand.builder()
                .currentHandleParam(doorDecorationService
                        .findDoorDecorationByName(DEFAULT_HANDLE_NAME, Handle.class)
                        .map(handle -> CurrentHandleParam.builder()
                                .handleId(handle.getId().toString())
                                .build())
                        .orElse(null))
                .currentPaintParam(doorDecorationService
                        .findDoorDecorationByName(DEFAULT_PAINT_NAME, Paint.class)
                        .map(paint -> CurrentPaintParam.builder()
                                .paintId(paint.getId().toString())
                                .build())
                        .orElse(null))
                .build();
    }

    public Page<Door> findDoors(PageCommand doorPage) {
        return doorService.findDoors(doorPage);
    }

    // 유저 정보를 찾아서 개인 문을 패치 문이 존재하지 않으면 새로 생성
    public Door patchMyDoor(DoorCommand doorRequest, String userId) {
        // 문 조회
        Users user = userService.findUser(userId);
        if (Objects.isNull(user.getDoor())) {
            throw new DoorNotCreatedException();
        }
        return patchDoor(user.getDoor(), doorRequest);
    }

    @Transactional
    public Integer useEraser(final String userId, final EraserSource source) {
        final Door door = findMyDoorOrDefault(userId);
        return switch (source) {
            case FREE -> doorService.useFreeEraser(door.getId());
            case REWARDED -> useRewardedEraser(userId, door);
        };
    }

    private Integer useRewardedEraser(final String userId, final Door door) {
        rewardedAdVerificationGuard.validateAndConsume(
                UUID.fromString(userId), RewardPurchaseType.PAID_ERASER, null, LocalDateTime.now());
        return door.getEraserCount();
    }

    public Door findDoor(final String doorId) {
        return doorService.findDoor(doorId);
    }

    public Door findDoorForUser(final String userId) {
        return doorService.findDoorForUser(userId);
    }

    public boolean isInyeonWith(final UUID viewerUserId, final UUID targetUserId) {
        return !viewerUserId.equals(targetUserId) && relationLoader.existsAcceptedBetween(viewerUserId, targetUserId);
    }

    public Set<UUID> findInyeonOwnerIds(final UUID viewerUserId, final Page<Door> doors) {
        return relationLoader.loadAcceptedPartnerIds(
                viewerUserId,
                doors.stream()
                        .map(Door::getUser)
                        .filter(Objects::nonNull)
                        .map(Users::getId)
                        .toList());
    }

    public List<Door> findDoors() {
        return doorService.findDoors();
    }

    public Door createDoor(final DoorCommand doorRequest, final Users user) {
        final Door door = Door.builder().build();
        door.setRelationShip(
                applyDecoration(CurrentDoorDecoration.builder().door(door).build(), doorRequest));

        userService.attachDoorIfAbsent(user.getId(), door);
        return userService.findUser(user.getId().toString()).getDoor();
    }

    public Door patchDoor(Door door, DoorCommand doorRequest) {
        doorService.updateDoor(door.setRelationShip(applyDecoration(door.getCurrentDoorDecoration(), doorRequest)));

        return doorService.findDoor(door.getId().toString());
    }

    private CurrentDoorDecoration applyDecoration(
            CurrentDoorDecoration currentDoorDecoration, final DoorCommand doorRequest) {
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

        return currentDoorDecoration;
    }

    public List<CurrentSign> findCurrentSigns(
            final Set<CurrentSignParam> currentSignRequests, final CurrentDoorDecoration currentDoorDecoration) {
        if (currentSignRequests.isEmpty()) {
            return List.of();
        }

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
