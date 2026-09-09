package umonaz.omnibus.api.news.request;

import io.swagger.v3.oas.annotations.media.Schema;
import umonaz.omnibus.news.rdb.constant.NewsContentType;

/**
 * 소식 등록·수정 요청. 운영자만 보낸다.
 *
 * <p>등록과 수정이 같은 모양이다. 수정을 필드별 부분 반영으로 두면 WEBVIEW 를 NATIVE 로 바꾸면서 본문만 보낸
 * 요청이 링크를 남겨 「본문도 있고 링크도 있는」 소식을 만든다. 내용을 한 번에 다 받고 통째로 바꾼다.
 *
 * <p>필드 제약을 여기 걸지 않는다. 「NATIVE 면 본문, WEBVIEW 면 http/https 링크」는 조합 규칙이라 필드 단위
 * 애노테이션으로는 절반밖에 적을 수 없고, 도메인({@code News})이 이미 같은 규칙을 들고 있다. 규칙이 두 벌이면
 * 한쪽만 고쳐지는 순간 어긋난다. 어긋난 요청은 NEWS-002 · NEWS-003 으로 나간다.
 *
 * @param contentType 본문을 앱이 그릴지(NATIVE) 웹뷰로 띄울지(WEBVIEW)
 * @param title 제목. 최대 100자
 * @param body NATIVE 소식의 본문. WEBVIEW 면 무시된다
 * @param linkUrl WEBVIEW 소식이 여는 주소. http · https 만 받는다. NATIVE 면 무시된다
 */
public record NewsRequest(
        @Schema(description = "본문을 앱이 직접 그릴지(NATIVE) 웹뷰로 띄울지(WEBVIEW)", example = "NATIVE") NewsContentType contentType,
        @Schema(description = "제목. 최대 100자", example = "9월 업데이트 안내") String title,
        @Schema(description = "NATIVE 소식의 본문", example = "9월 업데이트로 소품이 추가되었어요.", nullable = true) String body,
        @Schema(
                        description = "WEBVIEW 소식이 여는 주소. http · https 만 받는다",
                        example = "https://omnibus.example.com/news/2026-09",
                        nullable = true)
                String linkUrl) {}
