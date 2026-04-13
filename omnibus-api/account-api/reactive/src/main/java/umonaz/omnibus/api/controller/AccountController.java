package umonaz.omnibus.api.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;
import umonaz.omnibus.account.domain.model.command.NiceCallbackCommand;
import umonaz.omnibus.account.domain.service.NiceAccountService;
import umonaz.omnibus.account.domain.service.NiceCredentialIssuer;

@Controller
@RequiredArgsConstructor
@RequestMapping( value = "/account" )
public class AccountController {

    private final NiceCredentialIssuer niceCredentialIssuer;
    private final NiceAccountService niceAccountService;

    @RequestMapping( value = "/sign-up/nice", method = RequestMethod.GET )
    public Mono<String> processNiceSignUp( Model model ){
        return niceCredentialIssuer.issue()
                                   .doOnNext( response -> {
                                     model.addAttribute("niceForm", response);
                                   })
                                   .thenReturn("nice");
    }

    @ResponseBody
    @RequestMapping( value = "/sign-in/nice", method = RequestMethod.GET )
    public ResponseEntity<Mono<String>> processNiceSignIn( 
        @RequestParam("token_version_id") String tokenVersionId,
        @RequestParam("enc_data") String encData,
        @RequestParam("integrity_value") String integrityValue
    ){
        return ResponseEntity.ok().body(
            niceAccountService.authenticate( 
            NiceCallbackCommand.builder()
                               .encData(encData)
                               .integrityValue(integrityValue)
                               .tokenVersionId(tokenVersionId)
                               .build() 
            ).thenReturn("본인 인증이 완료되었어요!")
            );

    }

}
