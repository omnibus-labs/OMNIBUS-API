package umonaz.omnibus.index;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import umonaz.omnibus.index.dto.IndexResponse;
import umonaz.omnibus.response.ApiEntity;
import umonaz.omnibus.users.service.UserService;

@Controller
@RequiredArgsConstructor
public class IndexController implements IndexControllerSwagger {

    private final UserService userService;

    @RequestMapping(value = "/@{userCode}", method = RequestMethod.GET)
    @ResponseBody
    public ApiEntity<IndexResponse> search(@PathVariable String userCode) {
        return ApiEntity.ok(IndexResponse.of(userService.findUserByUserCode(userCode)));
    }
}
