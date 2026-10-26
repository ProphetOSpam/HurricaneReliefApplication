package com.one_half_men.annotations.strength;

import java.util.Collection;

public sealed interface ItemStrength<T, C extends Collection<T>> extends Strength<C> {
    public record Ignore<T, C extends Collection<T>>() implements ItemStrength<T, C> {
        @Override
        public double compare(C t) {
            return 1.0;
        }
    }

    public record Preferred<T, C extends Collection<T>>(T t) implements ItemStrength<T, C> {
        @Override
        public double compare(C c) {
            return c.contains(t) ? 1.0 : 0.5;
        }
    }

    public record Required<T, C extends Collection<T>>(T t) implements ItemStrength<T, C> {
        @Override
        public double compare(C c) {
            return c.contains(t) ? 1.0 : 0.0;
        }
    }
}
