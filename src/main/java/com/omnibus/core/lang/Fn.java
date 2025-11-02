package com.omnibus.core.lang;

import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

public class Fn {

    public static <T> T getOrHandle(T t, Supplier<? extends T> supplier){
        if(Objects.isNull(t)){
            return supplier.get();
        }
        return t;
    }

    public static <T> T getOrNull(T obj){
        return Objects.isNull(obj)? null: obj;
    }

    public static <T, R> R nullOrHandle(T obj, Function<? super T, ? extends R> function){
        return Objects.isNull(obj)? null: function.apply(obj);
    }

    public static <T> void ifNull(T t, Runnable run){
        if(Objects.isNull(t)) run.run();
    }

    public static <T> void ifPresent(T t, Consumer<? super T> consumer){
        if(Objects.nonNull(t)) consumer.accept(t);
    }

}
