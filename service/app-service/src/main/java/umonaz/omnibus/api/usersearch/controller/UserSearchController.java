package umonaz.omnibus.api.usersearch.controller;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import umonaz.omnibus.api.usersearch.response.UserSearchResponse;
import umonaz.omnibus.api.usersearch.swagger.UserSearchControllerSwagger;
import umonaz.omnibus.response.ApiEntity;
import umonaz.omnibus.support.LoginToken;
import umonaz.omnibus.users.facade.UserSearchFacade;

@RestController
@Validated
@RequiredArgsConstructor
@RequestMapping(value = "/api/users/search")
public class UserSearchController implements UserSearchControllerSwagger {

    private final UserSearchFacade userSearchFacade;

    /**
     * {@code /api/users/{userId}} 와 같은 경로 공간을 쓰지만 충돌하지 않는다. Spring 은 경로 변수보다 글자 그대로 일치하는 패턴을 먼저
     * 고른다.
     */
    @Override
    @RequestMapping(method = RequestMethod.GET)
    public ApiEntity<List<UserSearchResponse>> requestSearchUsers(
            @RequestParam(value = "q")
                    @NotBlank(message = "검색어를 입력해 주세요.")
                    @Size(min = 2, max = 50, message = "검색어는 2자 이상 50자 이하여야 합니다.")
                    String keyword,
            @LoginToken UUID loginUserId) {
        return ApiEntity.ok(userSearchFacade.search(loginUserId, keyword).stream()
                .map(UserSearchResponse::of)
                .toList());
    }
}
