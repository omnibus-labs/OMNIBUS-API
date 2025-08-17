package com.omnibus.controller.swagger;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import com.omnibus.dto.assets.AssetsResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;

@Tag(name = "assets", description = "이미지 관련 로직을 처리합니다.")
public interface AssetsControllerSwagger {

    @Operation(description = "모든 이미지를 불러옵니다", summary = "이미지 전체 조회")
    public ResponseEntity<List<AssetsResponse>> findImages();

    @Operation(description = "이미지를 암호화하여 업로드합니다", summary = "이미지 암호화 업로드")
    public ResponseEntity<AssetsResponse> requestUploadImage(final HttpServletRequest request ,  MultipartFile file);

    @Operation(description = "이미지를 불러옵니다", summary = "이미지 조회")
    public ResponseEntity<byte[]> requestLoadImage( final String path);
}
