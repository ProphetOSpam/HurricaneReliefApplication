package com.one_half_men.annotations.matchable;

import java.util.Collection;

public sealed interface ItemMatch<T, C extends Collection<T>> extends Matchable<C> {
    public record Ignore<T, C extends Collection<T>>() implements ItemMatch<T, C> {
        @Override
        public double match(C t) {
            return 1.0;
        }
    }

    public record Preferred<T, C extends Collection<T>>(T t) implements ItemMatch<T, C> {
        @Override
        public double match(C c) {
            return c.contains(t) ? 1.0 : 0.5;
        }
    }

    public record Required<T, C extends Collection<T>>(T t) implements ItemMatch<T, C> {
        @Override
        public double match(C c) {
            return c.contains(t) ? 1.0 : 0.0;
        }
    }
}
