package umonaz.omnibus.api;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@RequestMapping("/auth/pass")
@Controller
@RequiredArgsConstructor
public class AccountTestController {
    @ResponseBody
    @RequestMapping(value = "/redirect", method = RequestMethod.GET)
    public Mono<String> redirect(){
        return Mono.just("본인인증 성공!");
    }
}
