package com.one_half_men.annotations.matchable;

public record EqualsMatch<T>(T t) implements Matchable<T> {
    @Override
    public double match(T other) {
        return t.equals(other) ? 1.0 : 0.0;
    }
}
