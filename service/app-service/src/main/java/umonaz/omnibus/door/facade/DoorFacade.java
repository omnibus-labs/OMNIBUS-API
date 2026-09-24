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

    /**
     * 문을 새로 만들 때 붙이는 기본 꾸미기 — 시드 카탈로그의 「클래식 손잡이」와 「퍼플 도어」다.
     *
     * <p>예전에는 id 리터럴을 상수로 들고 있었다. 그 값은 시드가 이름에서 유도한 UUID 라
     * ({@code UUID.nameUUIDFromBytes("door_decoration:클래식_손잡이")}) 시드 key 를 한 글자만 고쳐도 조용히 어긋나고,
     * 시드를 거치지 않고 카탈로그를 채운 환경에는 그 행이 아예 없다. 그러면 id 로 찾는 조회가 예외를 던져 문 생성이
     * 통째로 실패한다 — 문을 아직 만들지 않은 신규 사용자의 {@code GET /api/mydoor} 가 전부 500 이 된다.
     *
     * <p>이름으로 카탈로그에서 찾아 붙인다. 이름은 응답과 꾸미기 탭에 그대로 나가는 값이라 코드와 데이터가 어긋나면
     * 눈에 보이고, 어느 환경에서 채웠든 같은 이름을 찾는다.
     */
    private static final String DEFAULT_HANDLE_NAME = "클래식 손잡이";

    private static final String DEFAULT_PAINT_NAME = "퍼플 도어";

    // 유저 정보를 찾아서 개인 문을 조회
    // 문이 존재하지 않으면 새로 생성
    public Door findMyDoorOrDefault(final String userId) {
        // 유저 검증
        Users user = userService.findUser(userId);

        if (Objects.isNull(user.getDoor())) {
            return createDoor(defaultDecorationCommand(), user);
        } else {
            return user.getDoor();
        }
    }

    /**
     * 카탈로그에서 찾아 온 기본 꾸미기 명령.
     *
     * <p>못 찾은 항목은 {@code null} 로 둔다. {@code applyDecoration} 이 {@code existsCurrentHandle} /
     * {@code existsCurrentPaint} 로 걸러 그 항목만 건너뛴다. 기본값을 못 골랐다고 문을 못 만들게 두면 카탈로그가 비어 있는
     * 환경에서 신규 사용자가 통째로 막히는데, 꾸미기가 빈 문은 예전과 같은 모습으로 내려갈 뿐이다.
     */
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
     * <p>재원을 switch 로 가른다. 재원마다 잔량이 있는 곳이 달라 차감 경로가 갈리는데, 상수를 늘리면 여기서 컴파일이 깨져 빠뜨릴 수 없다.
     *
     * <p>{@code REWARDED} 는 보상형 광고를 본 사실 하나를 쓴다. 무료 잔량을 건드리지 않으므로 응답의 잔량은 그대로이며, 「광고로 받은
     * 1회」는 따로 세지 않는다 — 리워드 자체가 이미 한 번 쓸 권리이고 소비 시점은 {@code rewarded_ad_verification} 이 적는다.
     * 그래서 응답 잔량은 언제나 <b>남은 무료</b>다. 앱은 그 값이 0 이면 다음 지우개부터 광고를 띄운다.
     *
     * <p><b>이 메서드가 트랜잭션을 연다.</b> 무료 차감만 있던 동안에는 필요 없었다 — {@code DoorService.useFreeEraser} 가 자기
     * 트랜잭션을 들고 있어 한 번의 UPDATE 로 끝났다. 리워드 소비는 그렇지 않다. 「잠그고 읽어 → 쓴 것으로 표시한다」가 한 트랜잭션
     * 안에서 일어나야 하며, 경계가 없으면 비관적 잠금이 서지 않고 <b>표시한 내용이 flush 되지 않아 같은 리워드를 몇 번이고 다시 쓸 수
     * 있다.</b> 나머지 다섯 기능은 각자의 파사드·유즈케이스가 이미 트랜잭션 안이라 이 자리만 비어 있었다.
     */
    @Transactional
    public Integer useEraser(final String userId, final EraserSource source) {
        final Door door = findMyDoorOrDefault(userId);
        return switch (source) {
            case FREE -> doorService.useFreeEraser(door.getId());
            case REWARDED -> useRewardedEraser(userId, door);
        };
    }

    /**
     * 광고로 받은 지우개 1회를 쓴다.
     *
     * <p>대상이 언제나 본인의 MY DOOR 라 리워드에 묶을 값이 없다. 그래서 {@code custom_data} 는
     * {@code {"purchaseType":"PAID_ERASER"}} 하나면 되고, 서버는 로그인 사용자와 기능만으로 리워드를 찾는다.
     */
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
     *
     * <p>주인이 없는 문(고아 문)은 후보에서 뺀다. 목록 조회가 이미 걸러 내지만, 한 건이라도 섞여 들어오면 여기서 NPE 가 나 페이지 전체가
     * 500 이 되므로 한 번 더 막는다.
     */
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

    /**
     * 문을 새로 만들고 요청받은 꾸미기를 함께 저장한다.
     *
     * <p>예전에는 빈 꾸미기만 저장하고 {@code doorRequest} 를 버렸다. 그래서 저장을 한 번도 하지 않은 사용자의 문이
     * {@code currentHandle: null} / {@code currentPaint: null} 로 내려갔고, 피드·Universe·My Door 가 저마다
     * 다른 fallback 을 그렸다.
     *
     * <p>꾸미기를 문과 같은 저장에 실어 보낸다. 저장한 뒤 다시 패치하면 트랜잭션이 갈려, 카탈로그 조회가 실패했을 때
     * 꾸미기가 빈 문만 남아 이 버그가 그대로 재현된다.
     *
     * <p>문을 붙이는 쪽({@link UserFacade#attachDoorIfAbsent})은 사용자 행을 잠그고 문이 여전히 없을 때만 붙인다. 겹쳐 들어온 다른
     * 요청이 먼저 문을 만들었으면 여기서 만든 문은 버려지고, 고아 문이 생기지 않는다.
     *
     * <p>돌려주는 문은 붙인 뒤 커밋된 사용자를 다시 읽어 얻는다. 먼저 만든 요청의 문일 수도 있고, 응답을 트랜잭션 밖에서 조립하므로
     * 연관이 다 채워진 채 읽어 와야 한다. 기존 문을 돌려줄 때({@link #findMyDoorOrDefault})와 같은 조회다.
     */
    public Door createDoor(final DoorCommand doorRequest, final Users user) {
        final Door door = Door.builder().build();
        door.setRelationShip(
                applyDecoration(CurrentDoorDecoration.builder().door(door).build(), doorRequest));

        userService.attachDoorIfAbsent(user.getId(), door);
        return userService.findUser(user.getId().toString()).getDoor();
    }

    /**
     * 꾸미기를 저장하고, 응답에 실을 문을 다시 읽어 돌려준다.
     *
     * <p>저장과 재조회를 갈라 둔 것은 응답을 트랜잭션 밖에서 만들기 때문이다. {@code open-in-view} 가 꺼져 있어
     * {@code DoorResponse} 를 조립하는 컨트롤러 시점엔 세션이 닫혀 있고, 연관이 하나라도 지연 로딩 상태로 남으면 500 이 난다.
     *
     * <p>저장과 같은 트랜잭션 안에서 다시 읽는 것으로는 이 문제가 풀리지 않는다. {@code save} 가 문을 영속성 컨텍스트에 올려
     * 두면 이어지는 조회가 그 인스턴스를 그대로 돌려주고, 그때 만들어진 지연 로딩 프록시(문 주인의 프로필 이미지 등)는
     * fetch join 을 걸어도 초기화되지 않는다. 저장은 커밋됐는데 PATCH 응답만 500 으로 떨어지던 원인이다.
     *
     * <p>{@link DoorService#updateDoor} 가 커밋되고 나서 {@link DoorService#findDoor} 를 부른다. 새 트랜잭션이라
     * 영속성 컨텍스트가 비어 있고, 연관을 처음부터 읽어 온다. 조회(GET /api/mydoor)가 쓰는 것과 같은 그래프다.
     */
    public Door patchDoor(Door door, DoorCommand doorRequest) {
        doorService.updateDoor(door.setRelationShip(applyDecoration(door.getCurrentDoorDecoration(), doorRequest)));

        return doorService.findDoor(door.getId().toString());
    }

    /**
     * 요청에 담긴 항목만 꾸미기에 덮어쓴다. 문 생성과 패치가 같은 규칙을 쓰도록 한곳에 둔다.
     *
     * <p>손잡이 layout 은 카탈로그의 position/size 위에 요청값을 얹으므로, id 만 보낸 요청도 좌표가 빈 채로 저장되지 않는다.
     */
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

    /**
     * 요청에 실린 표지판 목록을 문에 붙일 형태로 바꾼다. 목록 그대로가 저장될 전부이므로, 여기 없는 표지판은 고아 제거로 지워진다.
     *
     * <p>빈 목록이면 조회를 건너뛴다. 표지판을 전부 떼는 요청이 여기까지 오는데, 그대로 두면 {@code in ()} 이 붙은 질의가
     * 나가 데이터베이스에 따라 문법 오류가 된다. 결과가 빈 목록인 것은 어느 쪽이든 같다.
     */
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
