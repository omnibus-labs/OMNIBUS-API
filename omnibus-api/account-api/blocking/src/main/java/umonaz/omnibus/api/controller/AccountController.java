package umonaz.omnibus.api.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import umonaz.omnibus.account.domain.service.NiceAccountService;
import umonaz.omnibus.account.domain.service.NiceCredentialIssuer;
import umonaz.omnibus.api.swagger.AccountControllerSwagger;

@Controller
@RequiredArgsConstructor
@RequestMapping(value = "/account")
public class AccountController implements AccountControllerSwagger {

    private final NiceCredentialIssuer niceCredentialIssuer;
    private final NiceAccountService niceAccountService;

    @RequestMapping(value = "/sign-up/nice", method = RequestMethod.GET)
    public String processNiceSignUp(Model model) {
        model.addAttribute("niceForm", niceCredentialIssuer.issue());
        return "nice";
    }
}
