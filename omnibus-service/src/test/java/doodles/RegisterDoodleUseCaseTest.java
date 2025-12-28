package doodles;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ArgumentsSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import doodle.arguments.DoodleArgumentsProvider;
import lombok.extern.slf4j.Slf4j;
import umonaz.omnibus.doodle.domain.command.DoodleCommand;
import umonaz.omnibus.doodle.domain.model.entity.Doodles;
import umonaz.omnibus.doodle.usecase.RegisterDoodleUseCase;
import umonaz.omnibus.doodles.adapter.DoodleJpaSaver;
import umonaz.omnibus.room.exception.RoomNotFoundException;
import umonaz.omnibus.users.UserService;
import user.fixtures.UserForDoodleFixtures;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@Slf4j
public class RegisterDoodleUseCaseTest {

    @InjectMocks
    private RegisterDoodleUseCase registerDoodleUseCase;

    @InjectMocks
    private DoodleJpaSaver doodleSaver;

    @Mock
    private UserService userService;


    @ParameterizedTest
    @ArgumentsSource(DoodleArgumentsProvider.class)
    void givenDoodleCommand_whenRegister_thenRegisterDoodle(
        //given
        DoodleCommand doodleCommand
    ){

        //when
        lenient().when(userService.findUsers(isNull())).thenReturn( Collections.emptyList() );
        
        lenient().when(userService.findUsers(isNotNull())).thenReturn(
            List.of(
                UserForDoodleFixtures.of(UUID.fromString(doodleCommand.authorUserId())).getUserIncludingId(), 
                UserForDoodleFixtures.of(UUID.fromString(doodleCommand.ownerUserId())).getUserIncludingId()
            )
        );

        // DTO -> Entity(exclude id)
        Doodles doodles = doodleCommand.doodleContentCommand().toEntity();

        // 리플랙션으로 ID 주입
        try{
            Class<Doodles> doodlesClass = Doodles.class;

            Field field = doodlesClass.getDeclaredField("id");
            field.setAccessible(true);
            field.set(doodles, UUID.randomUUID());
        }
        catch(Exception exception){
            if (log.isInfoEnabled()) {
                log.info("id 주입에 실패했습니다(리플랙션 에러): {}", exception.getMessage());
            }
        }

        //then
        assertThrows(RoomNotFoundException.class, () -> registerDoodleUseCase.register( doodleCommand ));

    }


}
