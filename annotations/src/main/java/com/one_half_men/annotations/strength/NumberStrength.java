package com.one_half_men.annotations.strength;

public sealed interface NumberStrength<T extends Number> extends Strength<T> {
    public record Ignore<T extends Number>() implements NumberStrength<T> {
        @Override
        public double compare(T t) {
            return 1.0;
        }
    }

    public record Exact<T extends Number>(double n) implements NumberStrength<T> {
        @Override
        public double compare(T t) {
            return n == t.doubleValue() ? 1.0 : 0.0;
        }
    }

    public record Approximate<T extends Number>(double n) implements NumberStrength<T> {
        @Override
        public double compare(T t) {
            double tDouble = t.doubleValue();
            if (tDouble > n) {
                return 0.0;
            }

            double diff = (n - tDouble);

            return 1 / (1 + diff * diff);
        }
    }

    public record Greater<T extends Number>(double n) implements NumberStrength<T> {
        @Override
        public double compare(T t) {
            double tDouble = t.doubleValue();
            if (tDouble < n) {
                return 0.0;
            }

            return 1 / (1 + (tDouble - n));
        }
    }

    public record Less<T extends Number>(double n) implements NumberStrength<T> {
        @Override
        public double compare(T t) {
            double tDouble = t.doubleValue();
            if (tDouble > n) {
                return 0.0;
            }

            return 1 / (1 + (n - tDouble));
        }
    }

}
