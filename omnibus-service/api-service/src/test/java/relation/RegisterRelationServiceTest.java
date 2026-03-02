package relation;

import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import umonaz.omnibus.relation.domain.command.RelationCommand;
import umonaz.omnibus.relation.domain.model.constant.RelationName;
import umonaz.omnibus.relation.domain.model.constant.Status;
import umonaz.omnibus.relation.error.exception.LimitExceededRelationException;
import umonaz.omnibus.relation.port.out.RelationWriterPort;
import umonaz.omnibus.relation.usecase.RegisterRelationUseCase;
import umonaz.omnibus.relation.validator.RegisterRelationValidator;
import umonaz.omnibus.users.domain.model.entity.Users;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class RegisterRelationServiceTest {

    // register
    @InjectMocks
    private RegisterRelationUseCase registerRelationService;

    @Mock
    private RelationWriterPort.Saver relationSaver;

    @Mock
    private RegisterRelationValidator registerRelationValidator;

    @Test
    void 인연_맺기_제한_기능_테스트() {
        // given
        final UUID ownerId = UUID.randomUUID();
        
        final RelationCommand relationCommand = RelationCommand.builder()
                                                               .relationName( RelationName.FRIEND )
                                                               .status( Status.PENDING )
                                                               .targetId( UUID.randomUUID().toString() )
                                                               .build();
        // when
        // 존재하지 않는 유저 에 대한 예외처리
        when( registerRelationValidator.validateUser( any(UUID.class) , any(UUID.class)) )
                                       .thenReturn( Map.of( ownerId, mock(Users.class) ) );
        // 이미 관계가 등록된 유저에 대한 예외처리
        doNothing().when( registerRelationValidator ).validateDuplicate( any(UUID.class) , any(UUID.class));
        // 친구 최대 등록 인원 초과에 대한 예외처리(강제 예외 발생)
        doThrow( new LimitExceededRelationException() ).when( registerRelationValidator).validateMaxLimitNotExceeded( any(Users.class) );
        
        // then
        assertThrows( LimitExceededRelationException.class , () -> registerRelationService.register(ownerId, relationCommand));
    }

}
