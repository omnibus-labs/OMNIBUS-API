package umonaz.omnibus.api.ad.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.MediaType;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import umonaz.omnibus.ad.domain.command.DoorAdDeleteCommand;
import umonaz.omnibus.ad.domain.model.constant.DeleteSource;
import umonaz.omnibus.ad.domain.model.entity.AdImage;
import umonaz.omnibus.ad.domain.model.entity.DoorAd;
import umonaz.omnibus.ad.domain.model.vo.AdPosition;
import umonaz.omnibus.ad.exception.DoorAdAlreadyDeletedException;
import umonaz.omnibus.ad.exception.DoorAdNotFoundException;
import umonaz.omnibus.ad.facade.DoorAdFacade;
import umonaz.omnibus.advice.GlobalExceptionAdvice;
import umonaz.omnibus.auth.domain.nice.NiceAuthenticationToken;
import umonaz.omnibus.door.domain.model.Door;
import umonaz.omnibus.support.LoginTokenResolver;
import umonaz.omnibus.users.domain.model.entity.Users;

@DisplayName("DoorAdController — 전단지 삭제 API")
class DoorAdControllerTest {

    private MockMvc mockMvc;
    private DoorAdFacade doorAdFacade;

    private UUID loginUserId;
    private UUID doorAdId;
    private Door door;
    private Users doorOwner;

    @BeforeEach
    void setUp() {
        doorAdFacade = mock(DoorAdFacade.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new DoorAdController(doorAdFacade))
                .setCustomArgumentResolvers(new LoginTokenResolver())
                .setControllerAdvice(new GlobalExceptionAdvice())
                .build();

        loginUserId = UUID.randomUUID();
        doorAdId = UUID.randomUUID();
        door = Door.builder().id(UUID.randomUUID()).build();
        doorOwner = Users.builder().id(UUID.randomUUID()).build();

        NiceAuthenticationToken auth = NiceAuthenticationToken.of(List.of(), loginUserId, "token");
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(auth);
        SecurityContextHolder.setContext(context);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Nested
    @DisplayName("DELETE /api/door/ads/{adId}")
    class Delete {

        @Test
        @DisplayName("삭제하면 문·문 주인·삭제자·삭제 시각을 돌려준다")
        void 삭제결과를_돌려준다() throws Exception {
            LocalDateTime deletedAt = LocalDateTime.of(2026, 8, 30, 8, 30);
            given(doorAdFacade.deleteAd(eq(doorAdId), eq(loginUserId), any())).willReturn(deletedDoorAd(deletedAt));

            mockMvc.perform(delete("/api/door/ads/{adId}", doorAdId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"deleteSource\":\"FEED\",\"rewardedAdCompleted\":true}"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data.adId").value(doorAdId.toString()))
                    .andExpect(jsonPath("$.data.doorId").value(door.getId().toString()))
                    .andExpect(jsonPath("$.data.doorOwnerUserId")
                            .value(doorOwner.getId().toString()))
                    .andExpect(jsonPath("$.data.deletedByUserId").value(loginUserId.toString()))
                    .andExpect(jsonPath("$.data.deletedAt").exists());
        }

        @Test
        @DisplayName("deleteSource 를 명령으로 넘긴다")
        void deleteSource_전달() throws Exception {
            given(doorAdFacade.deleteAd(any(), any(), any())).willReturn(deletedDoorAd(LocalDateTime.now()));

            mockMvc.perform(delete("/api/door/ads/{adId}", doorAdId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"deleteSource\":\"MY_DOOR\"}"))
                    .andExpect(status().isOk());

            ArgumentCaptor<DoorAdDeleteCommand> captor = ArgumentCaptor.forClass(DoorAdDeleteCommand.class);
            verify(doorAdFacade).deleteAd(eq(doorAdId), eq(loginUserId), captor.capture());
            org.assertj.core.api.Assertions.assertThat(captor.getValue().deleteSource())
                    .isEqualTo(DeleteSource.MY_DOOR);
        }

        @Test
        @DisplayName("본문 없이 호출해도 지워진다 — 본문은 전체가 선택이다")
        void 본문없음_허용() throws Exception {
            given(doorAdFacade.deleteAd(any(), any(), any())).willReturn(deletedDoorAd(LocalDateTime.now()));

            mockMvc.perform(delete("/api/door/ads/{adId}", doorAdId)).andExpect(status().isOk());

            ArgumentCaptor<DoorAdDeleteCommand> captor = ArgumentCaptor.forClass(DoorAdDeleteCommand.class);
            verify(doorAdFacade).deleteAd(eq(doorAdId), eq(loginUserId), captor.capture());
            org.assertj.core.api.Assertions.assertThat(captor.getValue().deleteSource())
                    .isNull();
        }
    }

    @Nested
    @DisplayName("오류 응답")
    class Errors {

        @Test
        @DisplayName("없는 전단지는 AD-001(404)")
        void 없는전단지_404() throws Exception {
            given(doorAdFacade.deleteAd(any(), any(), any())).willThrow(new DoorAdNotFoundException());

            mockMvc.perform(delete("/api/door/ads/{adId}", doorAdId))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.error.errorCode").value("AD-001"));
        }

        @Test
        @DisplayName("이미 지워진 전단지는 AD-002(409) — 클라이언트는 문을 새로 고치면 된다")
        void 이미삭제됨_409() throws Exception {
            given(doorAdFacade.deleteAd(any(), any(), any())).willThrow(new DoorAdAlreadyDeletedException());

            mockMvc.perform(delete("/api/door/ads/{adId}", doorAdId))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.error.errorCode").value("AD-002"));
        }

        @Test
        @DisplayName("모르는 deleteSource 는 AD-004(400) — 오타를 조용히 버리지 않는다")
        void 모르는_deleteSource_400() throws Exception {
            mockMvc.perform(delete("/api/door/ads/{adId}", doorAdId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"deleteSource\":\"HOME\"}"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.error.errorCode").value("AD-004"));

            verifyNoInteractions(doorAdFacade);
        }

        @Test
        @DisplayName("UUID 가 아닌 adId 는 삭제하지 않는다")
        void 잘못된_adId_삭제안함() throws Exception {
            mockMvc.perform(delete("/api/door/ads/{adId}", "not-a-uuid"));

            verifyNoInteractions(doorAdFacade);
        }
    }

    private DoorAd deletedDoorAd(final LocalDateTime deletedAt) {
        DoorAd doorAd = DoorAd.builder()
                .id(doorAdId)
                .door(door)
                .doorOwner(doorOwner)
                .adImage(AdImage.builder().id(UUID.randomUUID()).build())
                .position(AdPosition.of(0.3, 0.4))
                .attachedAt(deletedAt.minusHours(12))
                .build();

        doorAd.delete(Users.builder().id(loginUserId).build(), DeleteSource.FEED, deletedAt);

        return doorAd;
    }
}
