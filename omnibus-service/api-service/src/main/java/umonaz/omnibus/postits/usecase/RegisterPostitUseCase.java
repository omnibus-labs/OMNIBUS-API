package umonaz.omnibus.postits.usecase;

import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import umonaz.omnibus.postit.domain.model.entity.Postit;
import umonaz.omnibus.postit.port.in.RegisterPostitService;
import umonaz.omnibus.postit.port.out.PostitSaver;
import umonaz.omnibus.service.annotation.UseCase;
import umonaz.omnibus.users.domain.model.entity.Users;

@UseCase
@RequiredArgsConstructor
public class RegisterPostitUseCase implements RegisterPostitService {

    private final PostitSaver postitSaver;

    @Override
    @Transactional
    public Postit register(Users authorUser, Users ownerUser, Postit postit) {
        
        postit.assignOwnerDoor( ownerUser );
        postit.assignAuthorUser( authorUser );

        return postitSaver.execute(postit);
    }

}
