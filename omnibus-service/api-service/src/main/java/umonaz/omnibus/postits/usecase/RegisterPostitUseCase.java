package umonaz.omnibus.postits.usecase;

import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import umonaz.omnibus.postit.domain.command.PostitCommand;
import umonaz.omnibus.postit.domain.model.entity.Postit;
import umonaz.omnibus.postit.exception.AttachOwnDoorForBiddenException;
import umonaz.omnibus.postit.exception.AttachTargetDoorNotFoundException;
import umonaz.omnibus.postit.port.in.RegisterPostitService;
import umonaz.omnibus.postit.port.out.PostitSaver;
import umonaz.omnibus.service.annotation.UseCase;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.port.out.UserLoader;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@UseCase
@RequiredArgsConstructor
public class RegisterPostitUseCase implements RegisterPostitService {

    private final PostitSaver postitSaver;
    private final UserLoader userLoader;

    @Override
    @Transactional
    public Postit register(UUID authorUserId, UUID ownerUserId, PostitCommand postitCommand) {

        List<UUID> ids = List.of(authorUserId,ownerUserId);
        List<Users> users = userLoader.loadByIds(ids);

        Map<UUID, Users> map = users.stream().collect(
                Collectors.toMap(Users::getId, Function.identity() )
        );

        if(map.size() != 2){
            throw new AttachOwnDoorForBiddenException();
        }

        Users authorUser = map.get(authorUserId);
        Users ownerUser = map.get(ownerUserId);

        if(Objects.isNull(ownerUser.getDoor())){
            throw new AttachTargetDoorNotFoundException();
        };


        Postit postit = postitCommand.toEntity();

        postit.assignOwnerUser( ownerUser );
        postit.assignAuthorUser( authorUser );

        return postitSaver.execute(postit);
    }

}
