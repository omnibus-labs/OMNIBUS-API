package umonaz.omnibus.api.relation.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.sql.Timestamp;
import java.time.Instant;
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
import umonaz.omnibus.advice.GlobalExceptionAdvice;
import umonaz.omnibus.auth.domain.nice.NiceAuthenticationToken;
import umonaz.omnibus.relation.domain.command.RelationCommand;
import umonaz.omnibus.relation.domain.command.RelationPatchCommand;
import umonaz.omnibus.relation.domain.model.Relation;
import umonaz.omnibus.relation.domain.model.constant.Status;
import umonaz.omnibus.relation.exception.RelationInvalidRequestException;
import umonaz.omnibus.relation.exception.RelationNotFoundException;
import umonaz.omnibus.relation.service.RelationService;
import umonaz.omnibus.support.LoginTokenResolver;
import umonaz.omnibus.users.domain.model.entity.Users;

@DisplayName("RelationController")
class RelationControllerTest {

    private MockMvc mockMvc;
    private RelationService relationService;
    private UUID loginUserId;

    @BeforeEach
    void setUp() {
        relationService = mock(RelationService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new RelationController(relationService))
                .setCustomArgumentResolvers(new LoginTokenResolver())
                .setControllerAdvice(new GlobalExceptionAdvice())
                .build();

        loginUserId = UUID.randomUUID();
        NiceAuthenticationToken auth = NiceAuthenticationToken.of(List.of(), loginUserId, "token");
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(auth);
        SecurityContextHolder.setContext(context);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private Relation stubRelation(final UUID relationId, final String relationName, final Status status) {
        Relation relation = mock(Relation.class);
        Users requester = Users.builder().id(UUID.randomUUID()).build();
        Users target = Users.builder().id(loginUserId).build();
        given(relation.getId()).willReturn(relationId);
        given(relation.getUser()).willReturn(requester);
        given(relation.getRelationUser()).willReturn(target);
        given(relation.getRelationName()).willReturn(relationName);
        given(relation.getStatus()).willReturn(status);
        given(relation.getCreatedAt()).willReturn(Timestamp.from(Instant.now()));
        return relation;
    }

    @Nested
    @DisplayName("PATCH /api/relation/{relationId} — 관계명 수정")
    class PatchRelationName {

        @Test
        @DisplayName("relation 필드로 관계명 수정 시 200과 갱신된 관계명 반환")
        void patchRelationName_success_returns200() throws Exception {
            UUID relationId = UUID.randomUUID();
            Relation relation = stubRelation(relationId, "아빠", Status.ACCEPTED);
            given(relationService.patchRelation(eq(relationId.toString()), eq(loginUserId), any()))
                    .willReturn(relation);

            mockMvc.perform(patch("/api/relation/{relationId}", relationId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"relation\": \"아빠\"}"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data.id").value(relationId.toString()))
                    .andExpect(jsonPath("$.data.relation").value("아빠"));

            ArgumentCaptor<RelationPatchCommand> captor = ArgumentCaptor.forClass(RelationPatchCommand.class);
            verify(relationService).patchRelation(eq(relationId.toString()), eq(loginUserId), captor.capture());
            assertThat(captor.getValue().relationName()).isEqualTo("아빠");
            assertThat(captor.getValue().status()).isNull();
        }

        @Test
        @DisplayName("관계명 앞뒤 공백은 제거되어 서비스로 전달")
        void patchRelationName_trimsWhitespace() throws Exception {
            UUID relationId = UUID.randomUUID();
            Relation relation = stubRelation(relationId, "옛 동료", Status.ACCEPTED);
            given(relationService.patchRelation(eq(relationId.toString()), eq(loginUserId), any()))
                    .willReturn(relation);

            mockMvc.perform(patch("/api/relation/{relationId}", relationId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"relation\": \"  옛 동료  \"}"))
                    .andExpect(status().isOk());

            ArgumentCaptor<RelationPatchCommand> captor = ArgumentCaptor.forClass(RelationPatchCommand.class);
            verify(relationService).patchRelation(eq(relationId.toString()), eq(loginUserId), captor.capture());
            assertThat(captor.getValue().relationName()).isEqualTo("옛 동료");
        }

        @Test
        @DisplayName("빈 관계명 요청 시 400 반환")
        void patchRelationName_blank_returns400() throws Exception {
            mockMvc.perform(patch("/api/relation/{relationId}", UUID.randomUUID())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"relation\": \"   \"}"))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(relationService);
        }

        @Test
        @DisplayName("10자를 넘는 관계명 요청 시 400 반환")
        void patchRelationName_tooLong_returns400() throws Exception {
            mockMvc.perform(patch("/api/relation/{relationId}", UUID.randomUUID())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"relation\": \"열한글자를넘기는관계명입니다\"}"))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(relationService);
        }

        @Test
        @DisplayName("HTML/제어문자가 섞인 관계명 요청 시 400 반환")
        void patchRelationName_forbiddenCharacter_returns400() throws Exception {
            mockMvc.perform(patch("/api/relation/{relationId}", UUID.randomUUID())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"relation\": \"<b>아빠</b>\"}"))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(relationService);
        }

        @Test
        @DisplayName("status와 relation 모두 없으면 400 반환")
        void patchRelation_emptyBody_returns400() throws Exception {
            mockMvc.perform(patch("/api/relation/{relationId}", UUID.randomUUID())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{}"))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("당사자가 아닌 관계 수정 시 400 반환 (RELATION-003)")
        void patchRelationName_notOwned_returns400() throws Exception {
            given(relationService.patchRelation(any(), eq(loginUserId), any()))
                    .willThrow(new RelationNotFoundException());

            mockMvc.perform(patch("/api/relation/{relationId}", UUID.randomUUID())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"relation\": \"friend\"}"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.error.errorCode").value("RELATION-003"));
        }
    }

    @Nested
    @DisplayName("PATCH /api/relation/{relationId} — 수락/거절")
    class PatchStatus {

        @Test
        @DisplayName("status 필드로 친구 요청 수락 시 200 반환")
        void patchStatus_accept_returns200() throws Exception {
            UUID relationId = UUID.randomUUID();
            Relation relation = stubRelation(relationId, "친구", Status.ACCEPTED);
            given(relationService.patchRelation(eq(relationId.toString()), eq(loginUserId), any()))
                    .willReturn(relation);

            mockMvc.perform(patch("/api/relation/{relationId}", relationId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"status\": \"accepted\"}"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data.status").value(Status.ACCEPTED.getDescription()));

            ArgumentCaptor<RelationPatchCommand> captor = ArgumentCaptor.forClass(RelationPatchCommand.class);
            verify(relationService).patchRelation(eq(relationId.toString()), eq(loginUserId), captor.capture());
            assertThat(captor.getValue().status()).isEqualTo(Status.ACCEPTED);
            assertThat(captor.getValue().relationName()).isNull();
        }

        @Test
        @DisplayName("내부 상태인 expired를 status로 지정하면 400 반환")
        void patchStatus_expired_returns400() throws Exception {
            mockMvc.perform(patch("/api/relation/{relationId}", UUID.randomUUID())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"status\": \"expired\"}"))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(relationService);
        }
    }

    @Nested
    @DisplayName("POST /api/relation — 인연 신청")
    class CreateRelation {

        @Test
        @DisplayName("자유 라벨로 인연을 신청하면 200과 입력한 관계명을 반환")
        void createRelation_freeLabel_returns200() throws Exception {
            UUID relationId = UUID.randomUUID();
            UUID targetId = UUID.randomUUID();
            Relation relation = stubRelation(relationId, "아빠", Status.PENDING);
            given(relationService.createRelation(eq(loginUserId), any())).willReturn(relation);

            mockMvc.perform(post("/api/relation")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"relation\": \"아빠\", \"targetId\": \"" + targetId + "\"}"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data.relation").value("아빠"));

            ArgumentCaptor<RelationCommand> captor = ArgumentCaptor.forClass(RelationCommand.class);
            verify(relationService).createRelation(eq(loginUserId), captor.capture());
            assertThat(captor.getValue().relationName()).isEqualTo("아빠");
            assertThat(captor.getValue().targetId()).isEqualTo(targetId.toString());
        }

        @Test
        @DisplayName("enum 시절 키(relationName)로 보내도 관계명으로 받는다")
        void createRelation_legacyKey_isAccepted() throws Exception {
            UUID targetId = UUID.randomUUID();
            Relation relation = stubRelation(UUID.randomUUID(), "친구", Status.PENDING);
            given(relationService.createRelation(eq(loginUserId), any())).willReturn(relation);

            mockMvc.perform(post("/api/relation")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"relationName\": \"친구\", \"targetId\": \"" + targetId + "\"}"))
                    .andExpect(status().isOk());

            ArgumentCaptor<RelationCommand> captor = ArgumentCaptor.forClass(RelationCommand.class);
            verify(relationService).createRelation(eq(loginUserId), captor.capture());
            assertThat(captor.getValue().relationName()).isEqualTo("친구");
        }

        @Test
        @DisplayName("관계명이 없으면 400 반환")
        void createRelation_missingRelation_returns400() throws Exception {
            mockMvc.perform(post("/api/relation")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"targetId\": \"" + UUID.randomUUID() + "\"}"))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(relationService);
        }

        @Test
        @DisplayName("10자를 넘는 관계명으로 신청하면 400 반환")
        void createRelation_tooLong_returns400() throws Exception {
            mockMvc.perform(post("/api/relation")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"relation\": \"열한글자를넘기는관계명입니다\", \"targetId\": \"" + UUID.randomUUID() + "\"}"))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(relationService);
        }
    }

    @Nested
    @DisplayName("POST /api/relation/sent/{relationId}/dismiss — 보낸 요청 숨김")
    class DismissSentRelation {

        @Test
        @DisplayName("보낸 요청 숨김 처리 시 200과 완료 메시지 반환")
        void dismissSentRelation_success_returns200() throws Exception {
            UUID relationId = UUID.randomUUID();

            mockMvc.perform(post("/api/relation/sent/{relationId}/dismiss", relationId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data").value("보낸 요청을 목록에서 숨김 처리하였습니다."));

            verify(relationService).dismissSentRelation(relationId.toString(), loginUserId);
        }

        @Test
        @DisplayName("본인이 보낸 요청이 아니면 400 반환 (RELATION-003)")
        void dismissSentRelation_notSender_returns400() throws Exception {
            willThrow(new RelationNotFoundException())
                    .given(relationService)
                    .dismissSentRelation(any(), eq(loginUserId));

            mockMvc.perform(post("/api/relation/sent/{relationId}/dismiss", UUID.randomUUID()))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.error.errorCode").value("RELATION-003"));
        }

        @Test
        @DisplayName("PENDING 상태가 아닌 요청 숨김 시 400 반환 (RELATION-005)")
        void dismissSentRelation_notPending_returns400() throws Exception {
            willThrow(new RelationInvalidRequestException())
                    .given(relationService)
                    .dismissSentRelation(any(), eq(loginUserId));

            mockMvc.perform(post("/api/relation/sent/{relationId}/dismiss", UUID.randomUUID()))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.error.errorCode").value("RELATION-005"));
        }
    }
}
