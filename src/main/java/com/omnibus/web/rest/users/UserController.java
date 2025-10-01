package com.omnibus.web.rest.users;

import java.util.List;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.omnibus.application.users.UserService;
import com.omnibus.core.dto.ApiEntity;
import com.omnibus.infra.annotation.VDUD;
import com.omnibus.web.rest.users.dto.UserResponse;
import com.omnibus.web.rest.users.swagger.UserControllerSwagger;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/users")
public class UserController implements UserControllerSwagger{

    private final UserService userService; 

    @Override
    @RequestMapping(method = RequestMethod.GET)
    public ApiEntity<List<UserResponse>> findUsers(){
        return ApiEntity.ok(
                userService.findUsers()
                           .stream()
                           .map(UserResponse::of)
                           .toList());
    }

    @Override
    @RequestMapping(value = "/{userId}", method = RequestMethod.GET)
    public ApiEntity<UserResponse> findUser(@PathVariable("userId") @VDUD String userId){
        return ApiEntity.ok(UserResponse.of(userService.findUser(userId)));
    }

    @Override
    @RequestMapping(value = "dummy", method = RequestMethod.GET)
    public ApiEntity<UserResponse> createDummyUser(){
        return ApiEntity.ok(UserResponse.of(userService.createDummyUser()));
    }
}
