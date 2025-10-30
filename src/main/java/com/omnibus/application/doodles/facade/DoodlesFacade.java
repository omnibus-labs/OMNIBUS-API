package com.omnibus.application.doodles.facade;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.omnibus.application.doodles.DoodleService;
import com.omnibus.application.users.UserService;
import com.omnibus.domain.doodles.Doodles;
import com.omnibus.domain.users.Users;
import com.omnibus.infrastructure.exception.BadRequestException;
import com.omnibus.presentation.rest.doodles.dto.DoodlesRequest;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
@Transactional
public class DoodlesFacade {

    private final UserService userService;

    private final DoodleService doodleService;

    /**
     * 피드(Feed)에서 보이는 다른 사용자의 문에 포스트잇을 생성하여 붙임
     * 
     * @param authorUserId(String)
     * @param ownerUserId(String)
     * @param DoodlesRequest(doodlesRequest)
     * @return Doodles 
     */
    public Doodles createDoodle(final String authorUserId,final String ownerUserId, final DoodlesRequest doodlesRequest){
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

        Doodles doodles = doodlesRequest.toEntity();
        ownerUser.getDoor().setRelationShip(doodles);
        doodles.setRelationShip(authorUser);

        return doodleService.createDoodle(doodles);
    }

}
