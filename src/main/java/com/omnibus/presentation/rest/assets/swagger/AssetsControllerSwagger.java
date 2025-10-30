package com.omnibus.presentation.rest.assets.swagger;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import com.omnibus.infrastructure.annotation.VDUD;
import com.omnibus.presentation.rest.assets.dto.AssetsResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;

@Tag(name = "assets", description = "파일 처리 API")
public interface AssetsControllerSwagger {

    @Operation(description = "모든 파일 불러옵니다", summary = "파일 전체 조회")
    public ResponseEntity<List<AssetsResponse>> findImages();

    @Operation(description = "파일을 암호화하여 업로드합니다", summary = "파일 암호화 업로드")
    public ResponseEntity<AssetsResponse> requestUploadFile(final HttpServletRequest request ,  MultipartFile file);

    @Operation(description = "오디오/비디오를 스트리밍 합니다", summary = "오디오/비디오 스트리밍")
    public ResponseEntity<StreamingResponseBody> requestStreamingFile(String path);

    @Operation(description = "이미지를 불러옵니다", summary = "이미지 조회")
    public ResponseEntity<byte[]> requestLoadImage(final String path);
}
