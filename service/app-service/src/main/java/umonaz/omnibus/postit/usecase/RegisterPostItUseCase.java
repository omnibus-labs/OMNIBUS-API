package umonaz.omnibus.postit.usecase;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import umonaz.omnibus.notification.service.DoorActivityNotifier;
import umonaz.omnibus.postit.domain.command.PostItCommand;
import umonaz.omnibus.postit.domain.model.entity.PostIt;
import umonaz.omnibus.postit.exception.AttachOwnDoorForBiddenException;
import umonaz.omnibus.postit.exception.AttachTargetDoorNotFoundException;
import umonaz.omnibus.postit.exception.PostItBlockedException;
import umonaz.omnibus.postit.port.in.RegisterPostItService;
import umonaz.omnibus.postit.port.out.PostItSaver;
import umonaz.omnibus.postit.quota.PostItAttachQuota;
import umonaz.omnibus.postit.validator.OwnerOnlyVisibilityValidator;
import umonaz.omnibus.service.annotation.UseCase;
import umonaz.omnibus.userblock.repository.UserBlockRepository;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.port.out.UserLoader;

@UseCase
@RequiredArgsConstructor
public class RegisterPostItUseCase implements RegisterPostItService {

    private final PostItSaver postitSaver;
    private final UserLoader userLoader;
    private final PostItAttachQuota postItAttachQuota;
    private final OwnerOnlyVisibilityValidator ownerOnlyVisibilityValidator;
    private final UserBlockRepository userBlockRepository;
    private final DoorActivityNotifier doorActivityNotifier;

    @Override
    @Transactional
    public PostIt register(UUID authorUserId, UUID ownerUserId, PostItCommand postitCommand) {

        List<UUID> ids = List.of(authorUserId, ownerUserId);
        List<Users> users = userLoader.loadByIds(ids);

        Map<UUID, Users> map = users.stream().collect(Collectors.toMap(Users::getId, Function.identity()));

        if (map.size() != 2) {
            throw new AttachOwnDoorForBiddenException();
        }

        Users authorUser = map.get(authorUserId);
        Users ownerUser = map.get(ownerUserId);

        if (Objects.isNull(ownerUser.getDoor())) {
            throw new AttachTargetDoorNotFoundException();
        }

        verifyNotBlocked(authorUserId, ownerUserId);

        postItAttachQuota.consume(authorUser, ownerUser);

        ownerOnlyVisibilityValidator.validateAndConsume(
                postitCommand.visibleToPublic(), authorUser, authorUserId, ownerUserId);

        PostIt postIt = postitCommand.toEntity();

        postIt.assignOwnerUser(ownerUser);
        postIt.assignAuthorUser(authorUser);

        PostIt registered = postitSaver.execute(postIt);

        doorActivityNotifier.notifyPostIt(ownerUserId, authorUserId, registered.getId());

        return registered;
    }

    private void verifyNotBlocked(final UUID authorUserId, final UUID ownerUserId) {
        if (userBlockRepository.existsByBlockerIdAndBlockedId(ownerUserId, authorUserId)
                || userBlockRepository.existsByBlockerIdAndBlockedId(authorUserId, ownerUserId)) {
            throw new PostItBlockedException();
        }
    }
}
