package com.one_half_men.annotations.matchable;

import java.util.function.Function;

import com.one_half_men.annotations.IQuery;

public record LambdaQuery<T>(Function<T, Double> fn) implements IQuery<T> {
    @Override
    public double matches(T t) {
        return fn.apply(t);
    }
}
