package umonaz.omnibus.api;

import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.auth.domain.NiceVerifiedUser;
import umonaz.omnibus.auth.service.AuthService.NiceAuthService;
import umonaz.omnibus.response.ApiEntity;
import umonaz.omnibus.users.domain.model.entity.Users;


@RestController
@RequiredArgsConstructor
@RequestMapping( value = "/auth" )
public class AuthController {

    private final NiceAuthService<Users> niceAuthService;

    @RequestMapping( value = "/register/nice", method = RequestMethod.POST )
    public ApiEntity<Users> handleNiceSignUpCallback(
        @RequestBody NiceVerifiedUser niceVerifiedUser
    ){  
        return ApiEntity.ok( niceAuthService.enroll(niceVerifiedUser) );
    }
}
