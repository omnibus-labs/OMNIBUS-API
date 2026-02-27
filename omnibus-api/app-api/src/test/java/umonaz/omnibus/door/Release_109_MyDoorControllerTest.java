package umonaz.omnibus.door;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ArgumentsSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Import;
import org.springframework.restdocs.RestDocumentationContextProvider;
import org.springframework.restdocs.RestDocumentationExtension;
import org.springframework.restdocs.mockmvc.RestDocumentationResultHandler;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.result.MockMvcResultHandlers;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.filter.CharacterEncodingFilter;
import door.argument.DoorArgumentsProvider;
import umonaz.omnibus.api.door.controller.MyDoorController;
import umonaz.omnibus.configuration.RestDocsConfig;
import umonaz.omnibus.door.domain.model.Door;
import umonaz.omnibus.door.facade.DoorFacade;

import static org.mockito.ArgumentMatchers.any;
// any(), list(), given(), when() etc ...
import static org.mockito.Mockito.*;
//status().isOk(), content() etc ...
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
//get(), post() etc ...
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
//documentationConfiguration(), document(), pathParameters(), parameterWithName()  etc ...
import static org.springframework.restdocs.mockmvc.MockMvcRestDocumentation.*;
//parameterWithName() etc ...
import static org.springframework.restdocs.request.RequestDocumentation.*;
// responseFields(), fieldWithPath() etc ...
import static org.springframework.restdocs.payload.PayloadDocumentation.*;

@TestInstance(Lifecycle.PER_CLASS)
@WebMvcTest(controllers = MyDoorController.class)
@Import(RestDocsConfig.class)
@ExtendWith(RestDocumentationExtension.class)
public class Release_109_MyDoorControllerTest {


    @SpringBootConfiguration
    @EnableAutoConfiguration
    @ComponentScan(basePackages = "umonaz.omnibus.api.door.controller")
    static class TestBootConfig{}

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private RestDocumentationResultHandler restDoc;

    @MockitoBean
    @Deprecated(since = "DoodleFacade는 DoodleService 인터페이스를 구현하므로, DoodleService로 모킹하는 것이 더 적절합니다. 추후 수정 예정")
    private DoorFacade doorFacade;

    @BeforeEach
    public void setUp( RestDocumentationContextProvider restDocumentationContextProvider){
        this.mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext)
                                      .addFilters(new CharacterEncodingFilter("UTF-8", true))
                                      .apply( documentationConfiguration(restDocumentationContextProvider))
                                      .alwaysDo(MockMvcResultHandlers.print())
                                      .alwaysDo(restDoc)
                                      .build();
    }
    /**
    * [요청] GET /mydoor - ads 필드 추가
    *   클라이언트에서는 문에 광고 이미지를 배치하는 기능이 구현되어 있는데,
    *  
    *  서버 응답에 ads 배열이 없어서 데이터를 받아올 수 없는 상황입니다.
    *  추가 요청 구조
    *  
    *  {
    *    "data": {
    *      "doorId": "...",
    *      "userName": "...",
    *      // ... 기존 필드들 ...
    *      "ads": [
    *        {
    *          "id": "ad-uuid-1",
    *          "adImageId": "ad-image-123",
    *          "imageUrl": "ads/sample.jpg",
    *          "linkUrl": null,  // ← nullable (링크 없는 광고도 가능)
    *          "position": {
    *            "dx": 0.7,
    *            "dy": 0.8
    *          }
    *        }
    *      ]
    *    }
    *  }
    */
    @Nested
    class DoorResponseTest{
        
        @ParameterizedTest
        @ArgumentsSource(DoorArgumentsProvider.class)
        public void 필드_응답_테스트(
            //given
            Door door
        ) throws Exception{

            //when
            when( doorFacade.findMyDoorOrDefault(any(String.class)) ).thenReturn(door);

            //then
            mockMvc.perform( get("/mydoor") )
                   .andExpect( status().isOk() )
                   .andDo(
                        restDoc.document(
                            responseFields(
                                fieldWithPath("success").description("요청 성공 여부"),
                                fieldWithPath("error").description("에러 목록"),
                                fieldWithPath("data").description("응답 데이터"),

                                fieldWithPath("data.doorId").description("문 아이디"),
                                fieldWithPath("data.userName").description("문 소유자 이름"),
                                fieldWithPath("data.userCode").description("유저 코드"),
                                fieldWithPath("data.profileImageUrl").description("문 소유자 프로필 이미지 URL"),
                                fieldWithPath("data.isInyeon").description("친구 여부"),
                                fieldWithPath("data.eraserCount").description("지우개 개수"),

                                fieldWithPath("data.currentPaint").description("현재 문에 배치된 Decoration(PAINT)"),
                                fieldWithPath("data.currentHandle").description("현재 문에 배치된 Decoration(HANDLE)"),

                                fieldWithPath("data.postits").description("문에 붙은 포스트잇 목록"),
                                fieldWithPath("data.postits[].id").description("포스트잇 아이디"),
                                fieldWithPath("data.postits[].color").description("포스트잇 색상 이름"),
                                fieldWithPath("data.postits[].position").description("포스트잇의 상대 좌표"),
                                fieldWithPath("data.postits[].position.dx").description("포스트잇의 상대 좌표"),
                                fieldWithPath("data.postits[].position.dy").description("포스트잇의 상대 좌표"),

                                fieldWithPath("data.signs").description("문에 배치된 표지판 목록"),

                                fieldWithPath("data.doodles").description("문에 배치된 낙서 목록"),
                                fieldWithPath("data.doodles[].id").description("낙서 아이디"),
                                fieldWithPath("data.doodles[].senderUserId").description("낙서 작성자 아이디"),
                                fieldWithPath("data.doodles[].doodleResponses").description("낙서 내용 목록"),
                                fieldWithPath("data.doodles[].doodleResponses[].color").description("낙서 내용 색상"),
                                fieldWithPath("data.doodles[].doodleResponses[].width").description("낙서 내용 선 굵기"),
                                fieldWithPath("data.doodles[].doodleResponses[].path").description("낙서 내용 경로"),
                                fieldWithPath("data.doodles[].doodleResponses[].path[].dx").description("낙서 내용 경로 상대 좌표"),
                                fieldWithPath("data.doodles[].doodleResponses[].path[].dy").description("낙서 내용 경로 상대 좌표"),
                                fieldWithPath("data.doodles[].createdAt").description("낙서 생성 시각"),

                                fieldWithPath("data.ads").description("문에 배치된 광고 목록")
                            )
                        )
                   );
        }
    }

}
