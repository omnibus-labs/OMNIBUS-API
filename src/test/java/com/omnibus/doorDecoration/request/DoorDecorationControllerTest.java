package com.omnibus.doorDecoration.request;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.servlet.MockMvc;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.omnibus.application.assets.AssetsService;
import com.omnibus.config.ResultWatcher;
import com.omnibus.domain.assets.Assets;
import com.omnibus.presentation.rest.door.decoration.constant.DoorDecorationType;
import com.omnibus.presentation.rest.door.decoration.dto.request.DoorDecorationRequest;
import com.omnibus.presentation.rest.door.decoration.service.DoorDecorationService;

import java.util.UUID;
import java.util.stream.Stream;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

@DisplayName("DoorDecorationControllerTest")
@ExtendWith(ResultWatcher.class)
@ActiveProfiles("test")
@SpringBootTest
@AutoConfigureMockMvc
@TestInstance(Lifecycle.PER_CLASS)
public class DoorDecorationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoSpyBean
    private DoorDecorationService decorationService;

    @MockitoBean
    private AssetsService assetsService;

    @Autowired
    private ObjectMapper objectMapper;

    private static final UUID optionId = UUID.randomUUID();

    @BeforeAll
    public void setUp(){

        //when
        when(assetsService.findAssets(any(String.class)))
        
        //then
        .thenReturn(Assets.builder().id(optionId).contentType("jpg").fileName("testFileName").build());
    }

    @Nested
    class createDoorDecoration_테스트{

        static Stream<Arguments> data(){
            return Stream.of(
                Arguments.of(
                    DoorDecorationRequest.builder()
                                         .name("문 장식1")
                                         .previewAssetsId(optionId.toString())
                                         .type(DoorDecorationType.HANDLE)
                                         .price(1000)
                                         .build()
                )
            );
        }

        @ParameterizedTest
        @MethodSource("data")
        void execute(
            //given
            DoorDecorationRequest doorDecorationRequest
        ) throws JsonProcessingException, Exception{
            //when
            mockMvc.perform(post("/doors/decoration").contentType(MediaType.APPLICATION_JSON_VALUE).content(objectMapper.writeValueAsString(doorDecorationRequest)));
                   
        }
    }

}
