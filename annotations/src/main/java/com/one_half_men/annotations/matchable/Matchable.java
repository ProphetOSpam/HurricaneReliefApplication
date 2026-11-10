package com.one_half_men.annotations.matchable;

public interface Matchable<T> {
    /**
     * Returns a percentage 0.0-1.0, signifying the strength of the match
     */
    public double match(T t);
}
