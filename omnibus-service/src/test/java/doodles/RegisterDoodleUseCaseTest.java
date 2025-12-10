package doodles;

import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.ArgumentsProvider;
import org.junit.jupiter.params.provider.ArgumentsSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.context.SpringBootTest;

import umonaz.omnibus.doodle.domain.command.DoodleCommand;
import umonaz.omnibus.doodle.port.out.DoodleSaver;
import umonaz.omnibus.doodle.usecase.RegisterDoodleUseCase;
import umonaz.omnibus.doodles.repository.DoodleRepository;
import umonaz.omnibus.users.UserService;

import static org.mockito.Mockito.*;

@SpringBootTest
@ExtendWith(MockitoExtension.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class RegisterDoodleUseCaseTest {

    // Test 대상
    @InjectMocks
    private RegisterDoodleUseCase registerDoodleUseCase;

    // 대상을 위한 의존성 주입 필요 객체 
    @Mock
    private UserService userService;

    // 대상을 위한 의존성 주입 필요 객체 
    @Mock
    private DoodleRepository doodleRepository;

    // 대상을 위한 의존성 주입 필요 객체 
    @Mock
    private DoodleSaver doodleSaver;

    // 테스트 데이터
    class DoodleCommandTestCase implements ArgumentsProvider{

        @Override
        public Stream<? extends Arguments> provideArguments(ExtensionContext context) throws Exception {
            return Stream.of(
                 Arguments.arguments(

                     /*
                      * 테스트 케이스 1
                      * 
                      */
                    
                )
            );
        }

    }

    @ParameterizedTest
    @ArgumentsSource(DoodleCommandTestCase.class)
    void givenDoodleCommand_whenRegister_thenRegisterDoodle(
        //given
        DoodleCommand doodleCommand
    ){
        //when
        when(userService.findUsers(anyList())).thenReturn(
            List.of()
        );
    }


}
