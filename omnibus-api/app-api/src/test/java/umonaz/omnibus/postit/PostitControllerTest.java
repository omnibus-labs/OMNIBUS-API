package umonaz.omnibus.postit;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.restdocs.RestDocumentationContextProvider;
import org.springframework.restdocs.RestDocumentationExtension;
import org.springframework.restdocs.mockmvc.RestDocumentationResultHandler;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.result.MockMvcResultHandlers;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.filter.CharacterEncodingFilter;
import postit.fixture.PostitFixture;
import umonaz.omnibus.api.postit.controller.PostitController;
import umonaz.omnibus.configuration.RestDocsConfig;
import umonaz.omnibus.postit.service.PostitService;
import java.util.List;
import java.util.UUID;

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
@WebMvcTest(controllers = PostitController.class)
@Import(RestDocsConfig.class)
@ExtendWith(RestDocumentationExtension.class)
public class PostitControllerTest {

    @SpringBootConfiguration
    @EnableAutoConfiguration
    @ComponentScan(basePackages = "umonaz.omnibus.api.postit.controller")
    static class TestBootConfig{}

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private RestDocumentationResultHandler restDoc;

    @Autowired
    private WebApplicationContext wac;

    @MockitoBean
    private PostitService postitService;

    @BeforeEach
    public void setUp( RestDocumentationContextProvider restDocumentationContextProvider ) {
        mockMvc = MockMvcBuilders.webAppContextSetup(wac)
                                 .apply( documentationConfiguration(restDocumentationContextProvider) )
                                 .alwaysDo( MockMvcResultHandlers.print() )
                                 .alwaysDo(restDoc)
                                 .addFilters(new CharacterEncodingFilter("UTF-8", true))
                                 .build();
    }

    @Test
    public void 특정_포스트잇_조회() throws Exception {

        //given
        final UUID postitId = UUID.randomUUID();

        //when
        when( postitService.findPostit( any(String.class) )).thenReturn( PostitFixture.포스트잇_응답_예시_1.getPostit() );

        mockMvc.perform( get("/postit/{id}", postitId) )
               .andDo( restDoc.document(
                    pathParameters(parameterWithName("id").description("포스트잇 아이디")),
                    responseFields(
                        fieldWithPath("success").description("요청 성공 여부"),
                        fieldWithPath("error").description("에러 목록"),
                        fieldWithPath("data").description("응답 데이터"),

                        fieldWithPath("data.id").description("포스트잇 아이디"),
                        fieldWithPath("data.senderUserId").description("포스트잇 작성자 유저 아이디"),
                        fieldWithPath("data.senderUserName").description("포스트잇 작성자 이름"),
                        fieldWithPath("data.senderUserProfileImageUrl").description("포스트잇 작성자 프로필 이미지 URL"),
                        fieldWithPath("data.content").description("포스트잇 내용"),
                        fieldWithPath("data.color").description("포스트잇 색상 이름")
                    )
               ))
        //then
             .andExpect( status().isOk() )
             .andExpect( content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON) ); 
    }
    

    @Test
    public void 사용자의_문_포스트잇_조회() throws Exception {

        //given
        final UUID userId = UUID.randomUUID();
        
        //when
        when( postitService.findPostitsByUserId( any(String.class) )).thenReturn( List.of(PostitFixture.포스트잇_응답_예시_1.getPostit()) );

        mockMvc.perform( get("/postit/by-user/{id}", userId) )
               .andDo( restDoc.document( 
                    pathParameters( parameterWithName("id").description("유저 아이디")),
                    responseFields(
                        fieldWithPath("success").description("요청 성공 여부"),
                        fieldWithPath("error").description("에러 목록"),
                        fieldWithPath("data").description("응답 데이터"),

                        fieldWithPath("data.active").description("문에 붙은 포스트잇(활성화된)"),
                        fieldWithPath("data.active[].id").description("포스트잇 아이디"),
                        fieldWithPath("data.active[].doorOwnerId").description("소유 문 아이디"),
                        fieldWithPath("data.active[].senderUserId").description("포스트잇 작성자 유저 아이디"),
                        fieldWithPath("data.active[].senderUserName").description("포스트잇 작성자 이름"),
                        fieldWithPath("data.active[].senderUserProfileImageUrl").description("포스트잇 작성자 프로필 이미지 URL"),
                        fieldWithPath("data.active[].content").description("포스트잇 내용"),
                        fieldWithPath("data.active[].color").description("포스트잇 색상 이름"),
                        fieldWithPath("data.active[].position").description("포스트잇 문 위 상대 좌표"),
                        fieldWithPath("data.active[].position.dx").description("포스트잇 문 위 상대 X 좌표"),
                        fieldWithPath("data.active[].position.dy").description("포스트잇 문 위 상대 Y 좌표"),
                        fieldWithPath("data.active[].hiddenRanges").description("포스트잇 가려진 텍스트 범위 목록"),
                        fieldWithPath("data.active[].hiddenRanges[].start").description("가려진 텍스트 시작 인덱스"),
                        fieldWithPath("data.active[].hiddenRanges[].end").description("가려진 텍스트 끝 인덱스"),
                        fieldWithPath("data.active[].createAt").description("포스트잇 생성 일시"),

                        fieldWithPath("data.archived").description("문에 붙은 포스트잇(보관된)")
                        // fieldWithPath("data.archived[].id").description("포스트잇 아이디"),
                        // fieldWithPath("data.archived[].senderUserId").description("포스트잇 작성자 유저 아이디"),
                        // fieldWithPath("data.archived[].senderUserName").description("포스트잇 작성자 이름"),
                        // fieldWithPath("data.archived[].senderUserProfileImageUrl").description("포스트잇 작성자 프로필 이미지 URL"),
                        // fieldWithPath("data.archived[].content").description("포스트잇 내용"),
                        // fieldWithPath("data.archived[].color").description("포스트잇 색상 이름"),
                        // fieldWithPath("data.archived[].archivedAt").description("포스트잇 보관 일시")

                    )
                    ))
                //then
                .andExpect( status().isOk() );
    } 


}
