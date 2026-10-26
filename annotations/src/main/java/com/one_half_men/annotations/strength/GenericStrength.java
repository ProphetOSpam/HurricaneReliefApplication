package com.one_half_men.annotations.strength;

public record GenericStrength<T>(T t) implements Strength<T> {
    @Override
    public double compare(T other) {
        return t.equals(other) ? 1.0 : 0.0;
    }
}
