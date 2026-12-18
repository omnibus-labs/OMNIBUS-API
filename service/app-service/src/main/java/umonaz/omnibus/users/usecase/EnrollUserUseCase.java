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

    private void applyConsentToSetting(final Users user, final OnboardConsentCommand consent) {
        final Setting setting = user.requireSetting();
        setting.setMarketingConsent(consent.marketingConsent());
        setting.setAdConsent(consent.adConsent());
        setting.getNotificationSetting().setEventNoti(consent.marketingConsent());
    }
}
