package umonaz.omnibus.news.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import umonaz.omnibus.news.rdb.constant.NewsContentType;

public record NewsRequest(
        @Schema(description = "본문을 앱이 직접 그릴지(NATIVE) 웹뷰로 띄울지(WEBVIEW)", example = "NATIVE") NewsContentType contentType,
        @Schema(description = "제목. 최대 100자", example = "9월 업데이트 안내") String title,
        @Schema(description = "NATIVE 소식의 본문", example = "9월 업데이트로 소품이 추가되었어요.", nullable = true) String body,
        @Schema(
                        description = "WEBVIEW 소식이 여는 주소. http · https 만 받는다",
                        example = "https://omnibus.example.com/news/2026-09",
                        nullable = true)
                String linkUrl) {}
