package umonaz.omnibus.news;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import umonaz.omnibus.news.dto.NewsDetailResponse;
import umonaz.omnibus.news.dto.NewsListResponse;
import umonaz.omnibus.news.dto.NewsRequest;
import umonaz.omnibus.news.facade.NewsAdminFacade;
import umonaz.omnibus.response.ApiEntity;
import umonaz.omnibus.validator.ValidUUID;

@RestController
@Validated
@RequiredArgsConstructor
@RequestMapping(value = "/api/admin/news")
public class NewsAdminController implements NewsAdminControllerSwagger {

    private final NewsAdminFacade newsAdminFacade;

    @Override
    @RequestMapping(method = RequestMethod.GET)
    public ApiEntity<NewsListResponse> requestFindAllNews(
            @RequestParam(value = "page", required = false, defaultValue = "1") @Min(value = 1, message = "최솟값이 1입니다.")
                    Integer page,
            @RequestParam(value = "pageSize", required = false, defaultValue = "20")
                    @Min(value = 1, message = "최솟값이 1입니다.")
                    @Max(value = 100, message = "최댓값이 100입니다.")
                    Integer pageSize) {
        return ApiEntity.ok(NewsListResponse.of(newsAdminFacade.findAll(PageRequest.of(page - 1, pageSize))));
    }

    @Override
    @RequestMapping(value = "/{newsId}", method = RequestMethod.GET)
    public ApiEntity<NewsDetailResponse> requestFindAnyNews(@PathVariable(value = "newsId") @ValidUUID String newsId) {
        return ApiEntity.ok(NewsDetailResponse.of(newsAdminFacade.findAny(UUID.fromString(newsId))));
    }

    @Override
    @RequestMapping(method = RequestMethod.POST)
    public ApiEntity<NewsDetailResponse> requestCreateNews(@RequestBody NewsRequest newsRequest) {
        return ApiEntity.ok(NewsDetailResponse.of(newsAdminFacade.create(
                newsRequest.contentType(), newsRequest.title(), newsRequest.body(), newsRequest.linkUrl())));
    }

    @Override
    @RequestMapping(value = "/{newsId}", method = RequestMethod.PATCH)
    public ApiEntity<NewsDetailResponse> requestPatchNews(
            @PathVariable(value = "newsId") @ValidUUID String newsId, @RequestBody NewsRequest newsRequest) {
        return ApiEntity.ok(NewsDetailResponse.of(newsAdminFacade.replaceContent(
                UUID.fromString(newsId),
                newsRequest.contentType(),
                newsRequest.title(),
                newsRequest.body(),
                newsRequest.linkUrl())));
    }

    @Override
    @RequestMapping(value = "/{newsId}/publish", method = RequestMethod.POST)
    public ApiEntity<NewsDetailResponse> requestPublishNews(@PathVariable(value = "newsId") @ValidUUID String newsId) {
        return ApiEntity.ok(NewsDetailResponse.of(newsAdminFacade.publish(UUID.fromString(newsId))));
    }

    @Override
    @RequestMapping(value = "/{newsId}/unpublish", method = RequestMethod.POST)
    public ApiEntity<NewsDetailResponse> requestUnpublishNews(
            @PathVariable(value = "newsId") @ValidUUID String newsId) {
        return ApiEntity.ok(NewsDetailResponse.of(newsAdminFacade.unpublish(UUID.fromString(newsId))));
    }
}
