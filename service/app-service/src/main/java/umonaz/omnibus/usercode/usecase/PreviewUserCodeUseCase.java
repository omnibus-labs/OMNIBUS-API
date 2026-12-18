package umonaz.omnibus.usercode.usecase;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.service.annotation.UseCase;
import umonaz.omnibus.usercode.domain.command.UserCodePreviewCommand;
import umonaz.omnibus.usercode.domain.model.UserCode;
import umonaz.omnibus.usercode.domain.model.UserCodeHold;
import umonaz.omnibus.usercode.domain.model.UserCodePreview;
import umonaz.omnibus.usercode.exception.PrefixExhaustedException;
import umonaz.omnibus.usercode.exception.UserCodeAlreadyAssignedException;
import umonaz.omnibus.usercode.port.in.PreviewUserCodeService;
import umonaz.omnibus.usercode.port.out.UserCodeHoldSaver;
import umonaz.omnibus.usercode.port.out.UserCodeLoader;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.port.out.UserLoader;

@UseCase
@RequiredArgsConstructor
public class PreviewUserCodeUseCase implements PreviewUserCodeService {

    private final UserLoader userLoader;
    private final UserCodeLoader userCodeLoader;
    private final UserCodeHoldSaver userCodeHoldSaver;

    private final SecureRandom random = new SecureRandom();

    @Override
    public UserCodePreview preview(final UUID userId, final UserCodePreviewCommand command) {
        final String prefix = UserCode.normalizePrefix(command.prefix());

        final Users user = userLoader.loadById(userId);
        if (!user.hasNoUserCode()) {
            throw new UserCodeAlreadyAssignedException();
        }

        final Set<Integer> assigned = new HashSet<>(userCodeLoader.loadAssignedSuffixes(prefix));
        final Set<Integer> excluded = Objects.isNull(command.excludeSuffixes()) ? Set.of() : command.excludeSuffixes();

        final List<Integer> candidates = new ArrayList<>(UserCode.CAPACITY_PER_PREFIX);
        for (int suffix = UserCode.MIN_SUFFIX; suffix <= UserCode.MAX_SUFFIX; suffix++) {
            if (!assigned.contains(suffix) && !excluded.contains(suffix)) {
                candidates.add(suffix);
            }
        }
        Collections.shuffle(candidates, random);

        final UserCodeHold hold = candidates.stream()
                .map(suffix -> userCodeHoldSaver.reserve(userId, new UserCode(prefix, suffix)))
                .flatMap(Optional::stream)
                .findFirst()
                .orElseThrow(PrefixExhaustedException::new);

        return UserCodePreview.builder()
                .hold(hold)
                .remainingCount(UserCode.CAPACITY_PER_PREFIX - assigned.size())
                .build();
    }
}
