package umonaz.omnibus.api;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import umonaz.omnibus.response.ApiEntity;
import umonaz.omnibus.users.rdb.entity.Users;

@RestController
@RequiredArgsConstructor
@RequestMapping( value = "/auth" )
public class AuthController {

    @RequestMapping( value = "/sign-up/nice/callback")
    public ApiEntity<Users> handleNiceSignUpCallback(
        @RequestParam("token_version_id") String tokenVersionId,
        @RequestParam("enc_data") String encData,
        @RequestParam("integrity_value") String integrityValue
    ){  
        return null;
    }
}
