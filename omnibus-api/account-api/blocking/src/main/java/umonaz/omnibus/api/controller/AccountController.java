package umonaz.omnibus.api.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import umonaz.omnibus.account.domain.model.command.NiceCallbackCommand;
import umonaz.omnibus.account.domain.service.NiceAccountService;
import umonaz.omnibus.account.domain.service.NiceCredentialIssuer;
import umonaz.omnibus.api.swagger.AccountControllerSwagger;
import umonaz.omnibus.users.domain.model.entity.Users;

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
