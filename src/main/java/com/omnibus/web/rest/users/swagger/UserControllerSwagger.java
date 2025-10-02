package com.omnibus.web.rest.users.swagger;

import java.util.List;
import com.omnibus.core.dto.ApiEntity;
import com.omnibus.infra.annotation.VDUD;
import com.omnibus.web.rest.users.dto.UserResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Users", description = "User API")
public interface UserControllerSwagger {

    @Operation(description = "모든 사용자를 조회합니다.", summary = "모든 사용자 조회")
    public ApiEntity<List<UserResponse>> findUsers();

    @Operation(description = "특정 사용자를 조회합니다.", summary = "특정 사용자 조회")
    public ApiEntity<UserResponse> findUser(@VDUD  String userId);

    @Operation(description = "더미 사용자를 생성합니다", summary = "더미 사용자 생성")
    public ApiEntity<UserResponse> createDummyUser();
} 
