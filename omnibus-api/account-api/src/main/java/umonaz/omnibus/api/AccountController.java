package umonaz.omnibus.api;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;
import umonaz.omnibus.account.service.NiceCredentialIssuer;

@Controller
@RequiredArgsConstructor
@RequestMapping( value = "/account/sign-up" )
public class AccountController {

    private final NiceCredentialIssuer niceCredentialIssuer;

    @RequestMapping( value = "/nice", method = RequestMethod.GET )
    public Mono<String> nice( Model model ){
        return niceCredentialIssuer.issue()
                                   .doOnNext( response -> {
                                    System.out.println( response );
                                     model.addAttribute("niceForm", response);
                                   })
                                   .thenReturn("nice");
    }
}
