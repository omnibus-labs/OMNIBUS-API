package umonaz.omnibus.doodles.swagger;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import umonaz.omnibus.doodles.request.DoodlesRequest;
import umonaz.omnibus.doodles.response.DoodlesResponse;
import umonaz.omnibus.global.annotation.VDUD;
import umonaz.omnibus.global.response.ApiEntity;

@Tag(name = "doodle", description = "낙서 API")
public interface DoodlesControllerSwagger  {

    @Operation(description = "피드(Feed)에서 보이는 다른 사용자의 문에 낙서를 생성한 뒤 해당 문의 전체 최신 낙서 데이터로 덮어씀.", summary = "피드(Feed)에 다른 사용자의 문에 낙서를 생성")
    public ApiEntity<DoodlesResponse> requestCreateDoodles(@VDUD String id , DoodlesRequest doodlesRequest);
} 
