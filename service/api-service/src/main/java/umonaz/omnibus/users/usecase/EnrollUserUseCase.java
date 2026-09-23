package umonaz.omnibus.users.usecase;

import java.util.Objects;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import umonaz.omnibus.consent.domain.command.OnboardConsentCommand;
import umonaz.omnibus.consent.port.out.UserConsentHistorySaver;
import umonaz.omnibus.door.domain.model.CurrentDoorDecoration;
import umonaz.omnibus.door.domain.model.Door;
import umonaz.omnibus.room.rdb.entity.Room;
import umonaz.omnibus.service.annotation.UseCase;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.domain.model.vo.Setting;
import umonaz.omnibus.users.exception.ConsentRequiredException;
import umonaz.omnibus.users.port.in.EnrollUserService;
import umonaz.omnibus.users.port.out.UserLoader;
import umonaz.omnibus.users.port.out.UserSaver;

@UseCase
@RequiredArgsConstructor
public class EnrollUserUseCase implements EnrollUserService {

    private final UserLoader userLoader;
    private final UserSaver userSaver;
    private final UserConsentHistorySaver userConsentHistorySaver;

    /**
     * 회원가입 온보딩.
     *
     * <p>필수 동의 검증은 컨트롤러의 Bean Validation 이 1차로 막지만, 서비스를 직접 호출하는 경로에서도 규칙이 유지되도록 여기서 한 번 더 확인한다.
     *
     * <p>재 온보딩(door 와 room 이 모두 있는 경우)은 기존 door/room 을 그대로 반환하고 동의는 반영하지 않는다. 이력 중복을 막기 위함이며, 동의 변경은 설정 API 가
     * 담당한다.
     *
     * <p>door 하나만으로 온보딩 완료를 판단하지 않는다. {@code GET /api/mydoor} 는 문이 없으면 door 만, 방 조회는 room 만 만들어 두므로, 가입 직후
     * 앱이 그쪽을 먼저 부르면 한쪽만 있는 사용자가 이 API 에 들어온다. door 만 보고 돌려보내면 room 이 끝내 비어 응답 조립에서 NPE(500)가 나고, 동의 이력도
     * 남지 않은 채 가입이 끝난다. 한쪽만 있는 상태는 온보딩 전 중간 상태로 보고, 없는 쪽만 만들어 채운 뒤 동의를 반영한다. 이미 있는 쪽을 새로 만들면 기존
     * door/room 이 고아가 되고 꾸미기가 사라지므로 덮어쓰지 않는다.
     *
     * <p>사용자 행은 잠그고 읽는다. {@code GET /api/mydoor} 의 문 생성과 겹치면 둘 다 문이 없다고 보고 각자 문을 만들어, 나중에 저장한
     * 쪽이 앞의 문을 고아로 남긴다. 잠근 채 읽으면 앞 요청이 커밋한 문을 보고 문은 만들지 않는다.
     */
    @Override
    @Transactional
    public Users enroll(final UUID userId, final OnboardConsentCommand consent) {
        if (Objects.isNull(consent) || !consent.hasRequiredConsents()) {
            throw new ConsentRequiredException();
        }

        final Users user = userLoader.loadForUpdateById(userId);
        if (Objects.nonNull(user.getDoor()) && Objects.nonNull(user.getRoom())) {
            return user;
        }

        if (Objects.isNull(user.getDoor())) {
            user.setRelationShip(
                    Door.builder().build(), CurrentDoorDecoration.builder().build());
        }
        if (Objects.isNull(user.getRoom())) {
            user.setRelationShip(Room.empty());
        }
        applyConsentToSetting(user, consent);

        final Users enrolled = userSaver.execute(user);
        userConsentHistorySaver.execute(consent.toHistories(enrolled.getId()));
        return enrolled;
    }

    /**
     * 선택 동의 2종은 이력과 별개로 현재 설정값에도 반영한다.
     *
     * <p>이벤트 알림은 성격상 영리목적의 광고성 정보라, 정보통신망법 제50조의 사전 수신동의 없이는 보낼 수 없다. 가입 시점(UserMapper)에는 알림 10종을 모두 켠
     * 상태로 시작하지만, 마케팅 동의를 거부한 사용자에게 켜진 채로 남으면 안 되므로 동의를 실제로 받는 이 지점에서 동의 값으로 확정한다. 나머지 7종은 서비스 알림이라
     * 동의와 무관하게 유지한다.
     */
    private void applyConsentToSetting(final Users user, final OnboardConsentCommand consent) {
        final Setting setting = user.requireSetting();
        setting.setMarketingConsent(consent.marketingConsent());
        setting.setAdConsent(consent.adConsent());
        setting.getNotificationSetting().setEventNoti(consent.marketingConsent());
    }
}
