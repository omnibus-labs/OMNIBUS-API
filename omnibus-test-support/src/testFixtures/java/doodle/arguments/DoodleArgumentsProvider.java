package doodle.arguments;

import static doodle.fixture.DoodleCommandFixture.*;

import java.util.stream.Stream;

import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.ArgumentsProvider;

public class DoodleArgumentsProvider implements ArgumentsProvider {

    @Override
    public Stream<? extends Arguments> provideArguments(ExtensionContext context) throws Exception {
        return Stream.of(
            Arguments.of(예시_낙서_1.getDoodleCommand()),
            Arguments.of(사용자_일부_누락_1.getDoodleCommand()),
            Arguments.of(사용자_누락.getDoodleCommand()),
            Arguments.of(내용_누락.getDoodleCommand())
        );
    }

}
