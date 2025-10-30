package com.omnibus.application.postits.facade;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import com.omnibus.application.postits.PostitService;
import com.omnibus.application.users.UserService;
import com.omnibus.domain.postits.Postits;
import com.omnibus.domain.users.Users;
import com.omnibus.infrastructure.exception.BadRequestException;
import com.omnibus.presentation.rest.postits.dto.request.PostitsRequest;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
@Transactional(propagation = Propagation.REQUIRED)
public class PostitsFacade {
    
    private final PostitService postitService;

    private final UserService userService;

    /**
     * 피드(Feed)에서 보이는 다른 사용자의 문에 포스트잇을 생성하여 붙임
     * 
     * @param authorUserId(String)
     * @param ownerUserId(String)
     * @param postitsRequest(PostitsRequest)
     * @return Postits 
     */
    @Transactional
    public Postits createPostit(final String authorUserId,final String ownerUserId ,final PostitsRequest postitsRequest){
        List<String> ids = List.of(authorUserId,ownerUserId);
        List<Users> users = userService.findUsers(ids.stream().map(UUID::fromString).toList());

        Map<String, Users> map = users.stream().collect(
            Collectors.toMap(user -> user.getId().toString(), user -> user)
        );

        if(map.size() != 2){
            throw new BadRequestException("예기치 않은 오류가 발생했습니다.");
        }

        Users authorUser = map.get(authorUserId);
        Users ownerUser = map.get(ownerUserId);
        
        if(Objects.isNull(ownerUser.getDoor())){
            throw new BadRequestException("해당 유저는 문을 만들지 않았습니다!");
        }

        Postits postit = postitsRequest.toEntity();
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
    public List<Postits> findPostits(final String userId){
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
    public Postits findPostit(final String postitId){
        return postitService.findPostit(UUID.fromString(postitId));
    }

    /**
     * 내 문(My Door)에 붙어있는 특정 포스트잇 수정
     * @param postitId(String)
     * @param postitsRequest(PostitsRequest)
     * @return Postits
     */
    public Postits patchPostit(final String postitId, final PostitsRequest postitsRequest){
        return postitService.patchPostit(UUID.fromString(postitId), postitsRequest);
    }
}
