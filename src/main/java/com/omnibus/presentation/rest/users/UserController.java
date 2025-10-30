package com.omnibus.presentation.rest.users;

import java.util.List;

import org.springframework.data.domain.PageRequest;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.omnibus.application.users.UserService;
import com.omnibus.core.dto.ApiEntity;
import com.omnibus.infrastructure.annotation.VDUD;
import com.omnibus.presentation.rest.users.dto.UserResponse;
import com.omnibus.presentation.rest.users.swagger.UserControllerSwagger;

import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestParam;


@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/users")
public class UserController implements UserControllerSwagger{

    private final UserService userService; 

    @Override
    @RequestMapping(method = RequestMethod.GET)
    public ApiEntity<List<UserResponse>> requestFindUsers(){
        return ApiEntity.ok(
                userService.findUsers()
                           .stream()
                           .map(UserResponse::of)
                           .toList());
    }

    @Override
    @RequestMapping(value = "/feed/sequence", method=RequestMethod.GET)
    public ApiEntity<List<UserResponse>> requestFeedUsers(
        @RequestParam(value = "userId", required = true) @VDUD String userId,
        @RequestParam(value = "page", required = false, defaultValue = "1")  @Min(value = 1, message = "최솟값이 1입니다.") Integer page,
        @RequestParam(value = "pageSize", required = false, defaultValue = "4")  @Min(value = 1, message = "최솟값이 1입니다.") Integer pageSize
    ) {
        return ApiEntity.ok(
            userService.findUsers(userId, PageRequest.of(page-1, pageSize))
                       .stream().map(UserResponse::of).toList()
        );
    }
    
    @Override
    @RequestMapping(value = "/{userId}", method = RequestMethod.GET)
    public ApiEntity<UserResponse> requestFindUser(@PathVariable("userId") @VDUD String userId){
        return ApiEntity.ok(UserResponse.of(userService.findUser(userId)));
    }

    @Override
    @RequestMapping(value = "dummy", method = RequestMethod.GET)
    public ApiEntity<UserResponse> requestCreateDummyUser(){
        return ApiEntity.ok(UserResponse.of(userService.createDummyUser()));
    }
}
