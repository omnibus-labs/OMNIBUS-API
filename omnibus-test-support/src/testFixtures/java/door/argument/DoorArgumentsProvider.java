package door.argument;

import java.util.stream.Stream;

import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.ArgumentsProvider;

import door.fixture.DoorFixture;

public class DoorArgumentsProvider implements ArgumentsProvider{

    @Override
    public Stream<? extends Arguments> provideArguments(ExtensionContext context) throws Exception {
        return Stream.of(
            Arguments.of(DoorFixture.예시_문_1.getDoor()),
            Arguments.of(DoorFixture.예시_문_2.getDoor())
        );
    }

}
