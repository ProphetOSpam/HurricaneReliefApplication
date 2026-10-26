package com.one_half_men.annotations.strength;

public interface Strength<T> {
    /**
     * Returns a percentage 0.0-1.0, signifying the strength of the match
     */
    double compare(T t);
}
