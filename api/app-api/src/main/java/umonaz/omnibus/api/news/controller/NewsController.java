package umonaz.omnibus.api.news.controller;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import umonaz.omnibus.api.news.response.NewsDetailResponse;
import umonaz.omnibus.api.news.response.NewsListResponse;
import umonaz.omnibus.api.news.swagger.NewsControllerSwagger;
import umonaz.omnibus.api.notification.response.UnreadCountResponse;
import umonaz.omnibus.news.facade.NewsFacade;
import umonaz.omnibus.response.ApiEntity;
import umonaz.omnibus.support.LoginToken;
import umonaz.omnibus.validator.ValidUUID;

@RestController
@Validated
@RequiredArgsConstructor
@RequestMapping(value = "/api/news")
public class NewsController implements NewsControllerSwagger {

    private final NewsFacade newsFacade;

    @Override
    @RequestMapping(method = RequestMethod.GET)
    public ApiEntity<NewsListResponse> requestFindNews(
            @RequestParam(value = "page", required = false, defaultValue = "1") @Min(value = 1, message = "최솟값이 1입니다.")
                    Integer page,
            @RequestParam(value = "pageSize", required = false, defaultValue = "20")
                    @Min(value = 1, message = "최솟값이 1입니다.")
                    @Max(value = 100, message = "최댓값이 100입니다.")
                    Integer pageSize,
            @LoginToken UUID loginUserId) {
        return ApiEntity.ok(NewsListResponse.of(
                newsFacade.findPublished(loginUserId, PageRequest.of(page - 1, pageSize)),
                newsFacade.countUnread(loginUserId)));
    }

    @Override
    @RequestMapping(value = "/unread-count", method = RequestMethod.GET)
    public ApiEntity<UnreadCountResponse> requestCountUnreadNews(@LoginToken UUID loginUserId) {
        return ApiEntity.ok(UnreadCountResponse.of(newsFacade.countUnread(loginUserId)));
    }

    @Override
    @RequestMapping(value = "/{newsId}", method = RequestMethod.GET)
    public ApiEntity<NewsDetailResponse> requestFindNewsDetail(
            @PathVariable(value = "newsId") @ValidUUID String newsId, @LoginToken UUID loginUserId) {
        return ApiEntity.ok(NewsDetailResponse.of(newsFacade.findPublishedDetail(UUID.fromString(newsId))));
    }

    @Override
    @RequestMapping(value = "/read-all", method = RequestMethod.POST)
    public ApiEntity<Void> requestReadAllNews(@LoginToken UUID loginUserId) {
        newsFacade.markAllRead(loginUserId);
        return ApiEntity.ok();
    }

    @Override
    @RequestMapping(value = "/{newsId}/read", method = RequestMethod.POST)
    public ApiEntity<Void> requestReadNews(
            @PathVariable(value = "newsId") @ValidUUID String newsId, @LoginToken UUID loginUserId) {
        newsFacade.markRead(loginUserId, UUID.fromString(newsId));
        return ApiEntity.ok();
    }

    @Override
    @RequestMapping(value = "/{newsId}/dismiss", method = RequestMethod.DELETE)
    public ApiEntity<Void> requestDismissNews(
            @PathVariable(value = "newsId") @ValidUUID String newsId, @LoginToken UUID loginUserId) {
        newsFacade.dismiss(loginUserId, UUID.fromString(newsId));
        return ApiEntity.ok();
    }
}
