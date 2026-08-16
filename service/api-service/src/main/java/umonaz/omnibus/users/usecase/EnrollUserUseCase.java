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
     * <p>재 온보딩(이미 door 가 있는 경우)은 기존 door/room 을 그대로 반환하고 동의는 반영하지 않는다. 이력 중복을 막기 위함이며, 동의 변경은 설정 API 가 담당한다.
     */
    @Override
    @Transactional
    public Users enroll(final UUID userId, final OnboardConsentCommand consent) {
        if (Objects.isNull(consent) || !consent.hasRequiredConsents()) {
            throw new ConsentRequiredException();
        }

        final Users user = userLoader.loadById(userId);
        if (user.getDoor() != null) {
            return user;
        }

        final Door door = Door.builder().build();
        final CurrentDoorDecoration currentDoorDecoration =
                CurrentDoorDecoration.builder().build();
        final Room room = Room.empty();

        user.setRelationShip(door, currentDoorDecoration);
        user.setRelationShip(room);
        applyConsentToSetting(user, consent);

        final Users enrolled = userSaver.execute(user);
        userConsentHistorySaver.execute(consent.toHistories(enrolled.getId()));
        return enrolled;
    }

    /** 선택 동의 2종은 이력과 별개로 현재 설정값에도 반영한다. */
    private void applyConsentToSetting(final Users user, final OnboardConsentCommand consent) {
        final Setting setting = user.requireSetting();
        setting.setMarketingConsent(consent.marketingConsent());
        setting.setAdConsent(consent.adConsent());
    }
}
