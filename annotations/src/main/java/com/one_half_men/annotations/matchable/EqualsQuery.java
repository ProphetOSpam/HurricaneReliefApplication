package com.one_half_men.annotations.matchable;

import com.one_half_men.annotations.IQuery;

public record EqualsQuery<T>(T t) implements IQuery<T> {
    @Override
    public double matches(T other) {
        return t.equals(other) ? 1.0 : 0.0;
    }
}
