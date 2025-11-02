package com.omnibus.core.lang;

import java.util.function.Consumer;
import java.util.function.Predicate;

public class When<T> {

    private final T t;

    private When(T t){ this.t = t; }

    public static <T> When<T> of(T t){ return new When<T>(t);}

    public When<T> when(Predicate<? super T> predicate, Consumer<? super T> consumer){ if(predicate.test(t)) consumer.accept(t); return this;}
}
