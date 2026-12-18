package umonaz.omnibus.usercode.facade;

import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import umonaz.omnibus.usercode.domain.command.UserCodeConfirmCommand;
import umonaz.omnibus.usercode.domain.command.UserCodePreviewCommand;
import umonaz.omnibus.usercode.domain.model.UserCodeAvailability;
import umonaz.omnibus.usercode.domain.model.UserCodeHold;
import umonaz.omnibus.usercode.domain.model.UserCodePreview;
import umonaz.omnibus.usercode.exception.HoldExpiredException;
import umonaz.omnibus.usercode.port.in.ConfirmUserCodeService;
import umonaz.omnibus.usercode.port.in.GetUserCodeAvailabilityService;
import umonaz.omnibus.usercode.port.in.PreviewUserCodeService;
import umonaz.omnibus.usercode.port.out.UserCodeHoldDeleter;
import umonaz.omnibus.usercode.port.out.UserCodeHoldLoader;
import umonaz.omnibus.usercode.service.UserCodeService;
import umonaz.omnibus.users.domain.model.entity.Users;

@Service
@RequiredArgsConstructor
public class UserCodeFacade implements UserCodeService {

    private final PreviewUserCodeService previewUserCodeService;
    private final ConfirmUserCodeService confirmUserCodeService;
    private final GetUserCodeAvailabilityService getUserCodeAvailabilityService;
    private final UserCodeHoldLoader userCodeHoldLoader;
    private final UserCodeHoldDeleter userCodeHoldDeleter;

    @Override
    public UserCodePreview previewUserCode(final UUID userId, final UserCodePreviewCommand command) {
        Stream.concat(
                        Optional.ofNullable(command.previousHoldId()).flatMap(userCodeHoldLoader::loadById).stream(),
                        userCodeHoldLoader.loadByUserId(userId).stream())
                .filter(hold -> hold.userId().equals(userId))
                .forEach(userCodeHoldDeleter::delete);

        return previewUserCodeService.preview(userId, command);
    }

    @Override
    public Users confirmUserCode(final UUID userId, final UserCodeConfirmCommand command) {
        final UserCodeHold hold = Optional.ofNullable(command.holdId())
                .flatMap(userCodeHoldLoader::loadById)
                .orElseThrow(HoldExpiredException::new);

        final Users confirmed = confirmUserCodeService.confirm(userId, hold, command.userCode());

        userCodeHoldDeleter.delete(hold);
        return confirmed;
    }

    @Override
    public UserCodeAvailability findAvailability(final String prefix) {
        return getUserCodeAvailabilityService.execute(prefix);
    }
}
