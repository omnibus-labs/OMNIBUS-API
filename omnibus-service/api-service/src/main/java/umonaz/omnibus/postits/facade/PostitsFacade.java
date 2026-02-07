package umonaz.omnibus.postits.facade;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.postit.domain.command.PostitsCommand;
import umonaz.omnibus.postit.domain.model.entity.Postit;
import umonaz.omnibus.postit.exception.AttachOwnDoorForBiddenException;
import umonaz.omnibus.postit.exception.AttachTargetDoorNotFoundException;
import umonaz.omnibus.postits.PostitService;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.facade.UserFacade;

@Component
@RequiredArgsConstructor
@Transactional(propagation = Propagation.REQUIRED)
public class PostitsFacade {
    
    private final PostitService postitService;

    private final UserFacade userService;

    /**
     * 피드(Feed)에서 보이는 다른 사용자의 문에 포스트잇을 생성하여 붙임
     * 
     * @param authorUserId(String)
     * @param ownerUserId(String)
     * @param postitsCommand(PostitsCommand)
     * @return Postits 
     */
    @Transactional
    public Postit createPostit(final String authorUserId,final String ownerUserId ,final PostitsCommand postitsCommand){
        List<String> ids = List.of(authorUserId,ownerUserId);
        List<Users> users = userService.findUsers(ids.stream().map(UUID::fromString).toList());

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
        }

        Postit postit = postitsCommand.toEntity();
        ownerUser.getDoor().setRelationShip(postit);
        postit.setRelationShip(authorUser);

        return postitService.createPostit(postit);
    }

    /**
     * 특정 사용자의 문(My Door 또는 다른 사용자의 Door)에 붙어있는 포스트잇 목록을 조회
     * 이 정보는 기존의 '문 정보 조회' API 응답에 포함해서 한번에 같이 전달하는 것이 효율적임
     * @param userId(String)
     * @return List<Postits> 
     */
    public List<Postit> findPostits(final String userId){
        Users user = userService.findUser(userId);

        if(Objects.nonNull(user.getDoor()) && Objects.nonNull(user.getDoor().getPostits()) &&  !user.getDoor().getPostits().isEmpty()){
            return user.getDoor().getPostits();
        }

        return Collections.emptyList();
    }

    /**
     * 포스트잇 조회
     * 
     * @param postitId(String)
     * @return Postits 
     */
    public Postit findPostit(final String postitId){
        return postitService.findPostit(UUID.fromString(postitId));
    }

    /**
     * 내 문(My Door)에 붙어있는 특정 포스트잇 수정
     * @param postitId(String)
     * @param postitsCommand(PostitsCommand)
     * @return Postits
     */
    public Postit patchPostit(final String postitId, final PostitsCommand postitsCommand){
        return postitService.patchPostit(UUID.fromString(postitId), postitsCommand);
    }
}
