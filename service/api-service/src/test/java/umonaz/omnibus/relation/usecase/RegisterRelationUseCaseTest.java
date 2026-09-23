package umonaz.omnibus.relation.usecase;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import umonaz.omnibus.event.PushCategory;
import umonaz.omnibus.event.PushRequestedEvent;
import umonaz.omnibus.event.publisher.EventPublisher;
import umonaz.omnibus.relation.domain.command.RelationCommand;
import umonaz.omnibus.relation.domain.model.Relation;
import umonaz.omnibus.relation.exception.LimitExceededRelationException;
import umonaz.omnibus.relation.port.out.RelationWriterPort;
import umonaz.omnibus.relation.validator.RegisterRelationValidator;
import umonaz.omnibus.users.domain.model.entity.Users;

@ExtendWith(MockitoExtension.class)
@DisplayName("RegisterRelationUseCase — 인연 요청")
class RegisterRelationUseCaseTest {

    @Mock
    private RelationWriterPort.Saver relationSaver;

    @Mock
    private RegisterRelationValidator registerRelationValidator;

    @Mock
    private EventPublisher eventPublisher;

    @InjectMocks
    private RegisterRelationUseCase registerRelationUseCase;

    private UUID requesterId;
    private UUID targetId;
    private Users requester;

    @BeforeEach
    void setUp() {
        requesterId = UUID.randomUUID();
        targetId = UUID.randomUUID();
        requester = Users.builder().id(requesterId).build();
        given(registerRelationValidator.validateUser(requesterId, targetId))
                .willReturn(Map.of(
                        requesterId,
                        requester,
                        targetId,
                        Users.builder().id(targetId).build()));
    }

    @Test
    @DisplayName("요청을 저장하면 요청받은 사람에게 INYEON_REQUEST 푸시를 요청한다")
    void 요청받은_사람에게_푸시() {
        UUID relationId = UUID.randomUUID();
        given(registerRelationValidator.validateMaxLimitNotExceeded(requester)).willReturn(requester);
        given(relationSaver.execute(any(Relation.class)))
                .willReturn(Relation.builder().id(relationId).build());

        registerRelationUseCase.register(requesterId, command());

        then(eventPublisher)
                .should()
                .publish(new PushRequestedEvent(PushCategory.INYEON_REQUEST, targetId, requesterId, relationId, null));
    }

    @Test
    @DisplayName("요청이 거절되면 푸시도 요청하지 않는다")
    void 거절되면_푸시없음() {
        given(registerRelationValidator.validateMaxLimitNotExceeded(requester))
                .willThrow(new LimitExceededRelationException());

        assertThatThrownBy(() -> registerRelationUseCase.register(requesterId, command()))
                .isInstanceOf(LimitExceededRelationException.class);

        then(eventPublisher).shouldHaveNoInteractions();
    }

    private RelationCommand command() {
        return RelationCommand.builder()
                .relationName("친구")
                .targetId(targetId.toString())
                .build();
    }
}
