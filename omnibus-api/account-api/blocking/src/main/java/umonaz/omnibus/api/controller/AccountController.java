package umonaz.omnibus.api.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import umonaz.omnibus.account.domain.model.command.NiceCallbackCommand;
import umonaz.omnibus.account.domain.service.NiceAccountService;
import umonaz.omnibus.account.domain.service.NiceCredentialIssuer;
import umonaz.omnibus.api.swagger.AccountControllerSwagger;
import umonaz.omnibus.auth.domain.NiceVerifiedUser;
import umonaz.omnibus.auth.service.AuthService;
import umonaz.omnibus.service.UserCredentialService;
import umonaz.omnibus.users.domain.model.entity.Users;

@Controller
@RequiredArgsConstructor
@RequestMapping( value = "/account" )
public class AccountController implements AccountControllerSwagger {

    private final NiceCredentialIssuer niceCredentialIssuer;
    private final NiceAccountService niceAccountService;
    private final AuthService.NiceAuthService<Users> niceAuthService;
    private final UserCredentialService userService;

    @RequestMapping( value = "/sign-up/nice", method = RequestMethod.GET )
    public String processNiceSignUp( Model model ){
        model.addAttribute( "niceForm", niceCredentialIssuer.issue() );
        return "nice";
    }

    @RequestMapping( value = "/verified/sign-up/nice", method = RequestMethod.GET )
    public String processNiceSignIn(
            @RequestParam("token_version_id") String tokenVersionId,
            @RequestParam("enc_data") String encData,
            @RequestParam("integrity_value") String integrityValue,
            final HttpServletRequest request,
            final HttpServletResponse response
            ){

        NiceVerifiedUser verifiedUser = niceAccountService.authenticate(
                NiceCallbackCommand.builder()
                        .encData(encData)
                        .integrityValue(integrityValue)
                        .tokenVersionId(tokenVersionId)
                        .build()
        );

        userService.certificate( niceAuthService.enroll( verifiedUser ), request, response );

        return "redirect:/api/auth/token";
    }
}
