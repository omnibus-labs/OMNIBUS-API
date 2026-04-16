package umonaz.omnibus.api.index;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import umonaz.omnibus.api.users.response.UserResponse;
import umonaz.omnibus.response.ApiEntity;
import umonaz.omnibus.users.service.UserService;
import umonaz.omnibus.validator.ValidUUID;

@Controller
@RequiredArgsConstructor
public class IndexController implements IndexControllerSwagger {

    private final UserService userService;

    @RequestMapping( value = "/{id}", method = RequestMethod.GET )
    @ResponseBody
    public ApiEntity<UserResponse> search(@ValidUUID @PathVariable String id ) {
        return ApiEntity.ok( UserResponse.of( userService.findUser(id)) );
    }
}
