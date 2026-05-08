package umonaz.omnibus.api.swagger;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.ui.Model;

@Tag(name = "account", description = "회원가입 API")
public interface AccountControllerSwagger {

    @Operation(description = "나이스 본인인증 진행 URL", summary = "나이스 본인인증")
    String processNiceSignUp(Model model);

    @Operation(description = "나이스 본인인증 검증 성공 처리", summary = "본인인증 성공 처리")
    String processNiceSignIn(
            String tokenVersionId,
            String encData,
            String integrityValue,
            final HttpServletRequest request,
            final HttpServletResponse response);
}
