package com.one_half_men.annotations.matchable;

import java.util.Collection;

import com.one_half_men.annotations.IQuery;

public sealed interface ItemQuery<T, C extends Collection<T>> extends IQuery<C> {
    public record Ignore<T, C extends Collection<T>>() implements ItemQuery<T, C> {
        @Override
        public double matches(C t) {
            return 1.0;
        }
    }

    public record Preferred<T, C extends Collection<T>>(T t) implements ItemQuery<T, C> {
        @Override
        public double matches(C c) {
            return c.contains(t) ? 1.0 : 0.5;
        }
    }

    public record Required<T, C extends Collection<T>>(T t) implements ItemQuery<T, C> {
        @Override
        public double matches(C c) {
            return c.contains(t) ? 1.0 : 0.0;
        }
    }
}
