package com.omnibus.presentation.rest.users.swagger;

import java.util.List;
import com.omnibus.core.dto.ApiEntity;
import com.omnibus.infrastructure.annotation.VDUD;
import com.omnibus.presentation.rest.users.dto.UserResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Min;

@Tag(name = "Users", description = "유저 API")
public interface UserControllerSwagger {

    @Operation(description = "모든 사용자를 조회합니다.", summary = "모든 사용자 조회")
    public ApiEntity<List<UserResponse>> requestFindUsers();

    @Operation(description = "특정 사용자를 조회합니다.", summary = "특정 사용자 조회")
    public ApiEntity<UserResponse> requestFindUser(@VDUD  String userId);

    @Operation(description = "더미 사용자를 생성합니다", summary = "더미 사용자 생성")
    public ApiEntity<UserResponse> requestCreateDummyUser();

    @Operation(description = "사용자가 문을 선택했을 때, 앞으로 스와이프할 전체 피드의 순서를 받습니다", summary = "피드 순서 조회")
    public ApiEntity<List<UserResponse>> requestFeedUsers(
        @VDUD String userId,
        @Min(value = 1, message = "최솟값이 1입니다.") Integer page,
        @Min(value = 1, message = "최솟값이 1입니다.") Integer pageSize
    );
} 
