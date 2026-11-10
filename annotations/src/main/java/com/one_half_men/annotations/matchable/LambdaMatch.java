package com.one_half_men.annotations.matchable;

import java.util.function.Function;

public record LambdaMatch<T>(Function<T, Double> fn) implements Matchable<T> {
    @Override
    public double match(T t) {
        return fn.apply(t);
    }
}
