package umonaz.omnibus.postits.facade;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.postit.domain.command.PostitCommand;
import umonaz.omnibus.postit.domain.model.entity.Postit;
import umonaz.omnibus.postit.exception.AttachOwnDoorForBiddenException;
import umonaz.omnibus.postit.exception.AttachTargetDoorNotFoundException;
import umonaz.omnibus.postit.port.in.EditPostitService;
import umonaz.omnibus.postit.port.in.GetPostitByUserIdService;
import umonaz.omnibus.postit.port.in.GetPostitService;
import umonaz.omnibus.postit.port.in.RegisterPostitService;
import umonaz.omnibus.postit.service.PostitService;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.port.in.GetUserService;

@Component
@RequiredArgsConstructor
public class PostitFacade implements PostitService{

    //usecase
    private final GetPostitService getPostitService;
    private final GetPostitByUserIdService getPostitByUserIdService;

    private final RegisterPostitService registerPostitService;
    private final EditPostitService editPostitService;

    private final GetUserService getUserService;

    /**
     * 피드(Feed)에서 보이는 다른 사용자의 문에 포스트잇을 생성하여 붙임
     * 
     * @param authorUserId(String)
     * @param ownerUserId(String)
     * @param postitsCommand(PostitsCommand)
     * @return Postits 
     */
    @Override
    public Postit createPostit(final String authorUserId,final String ownerUserId ,final PostitCommand postitsCommand){
        List<String> ids = List.of(authorUserId,ownerUserId);
        List<Users> users = getUserService.execute(ids.stream().map(UUID::fromString).toList());

        Map<String, Users> map = users.stream().collect(
            Collectors.toMap(user -> user.getId().toString(), user -> user)
        );

        if(map.size() != 2){
            throw new AttachOwnDoorForBiddenException();
        }

        Users authorUser = map.get(authorUserId);
        Users ownerUser = map.get(ownerUserId);
        
        if(Objects.isNull(ownerUser.getDoor())){
            throw new AttachTargetDoorNotFoundException();
        };
        return registerPostitService.register( authorUser, ownerUser, postitsCommand.toEntity() );
    }


    /**
     * 특정 사용자의 문(My Door 또는 다른 사용자의 Door)에 붙어있는 포스트잇 목록을 조회
     * 이 정보는 기존의 '문 정보 조회' API 응답에 포함해서 한번에 같이 전달하는 것이 효율적임
     * @param userId(String)
     * @return List<Postits> 
     */
    @Override
    public List<Postit> findPostitsByUserId(String userId) {
        return getPostitByUserIdService.execute( UUID.fromString(userId) );
    }


    /**
     * 포스트잇 조회
     * 
     * @param postitId(String)
     * @return Postits 
     */
    @Override
    public Postit findPostit(final String postitId){
        return getPostitService.execute( UUID.fromString(postitId) );
    }

    /**
     * 내 문(My Door)에 붙어있는 특정 포스트잇 수정
     * @param postitId(String)
     * @param postitsCommand(PostitsCommand)
     * @return Postits
     */
    @Override
    public Postit patchPostit(final String postitId, final PostitCommand postitsCommand){
        return editPostitService.patch( UUID.fromString(postitId), postitsCommand );
    }

}
