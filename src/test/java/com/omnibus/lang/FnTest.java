package com.omnibus.lang;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import com.omnibus.config.ResultWatcher;
import com.omnibus.core.lang.Fn;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@DisplayName("Fn 유틸 테스트")
@ExtendWith(ResultWatcher.class)
public class FnTest {

    @Test
    void getOrHandleTest(){
        //given
        String value = null;

        //when
        String result = Fn.getOrHandle(value, () -> "test");

        //then
        assertEquals(result, "test");
    }

    @Test
    void getOrNullTest(){
        //given
        String value = null;

        //when
        String result = Fn.getOrNull(value);

        //then
        assertEquals(result, null);
    }

    @Test
    void nullOrHandleTest(){
        //given
        String value = "test";

        //when
        String result = Fn.nullOrHandle(value, (v) -> "changeValue");

        //then
        assertEquals(result, "changeValue");
    }

    @Test
    void ifNullTest(){
        //given
        String value = null;

        //when
        Fn.ifNull(value, () -> {log.info("value");});

    }

    @Test
    void ifPresentTest(){
        //given
        String value = null;

        //when
        Fn.ifPresent(value, (v) -> {});
    }


}
