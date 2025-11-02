package com.omnibus.lang;

import java.util.stream.IntStream;
import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import com.omnibus.config.ResultWatcher;
import com.omnibus.core.lang.When;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@DisplayName("when 유틸 테스트")
@ExtendWith(ResultWatcher.class)
public class WhenTest {

    @ParameterizedTest
    @MethodSource("testCase")
    void whenTest(
        // given
        String... values
    ){

        //when
        When.of(values)
            .when( (v) -> v.length < 3, (v) -> {
                log.info("values length is less than 3: " + v.length);
            });
    }

    private static Stream<Arguments> testCase(){
        return Stream.of(
            Arguments.of((Object) new String[]{"test1", "test2"}),
            Arguments.of((Object) new String[]{"test1", "test2", "test3"}),
            Arguments.of((Object) IntStream.range(0, 20).mapToObj(index -> (String) ("test" + (index+1))).toArray(String[]::new)) 
        );
    }
}
