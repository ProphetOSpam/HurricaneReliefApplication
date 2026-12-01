package com.one_half_men.annotations.matchable;

import static java.lang.Double.max;

import com.one_half_men.annotations.IQuery;

public sealed interface NumberQuery<T extends NumberQuery.Amount> extends IQuery<T> {
    public static interface Amount {
        public double get();
    }

    public record Ignore<T extends Amount>() implements NumberQuery<T> {
        @Override
        public double matches(T t) {
            return 1.0;
        }
    }

    public record Exact<T extends Amount>(double n) implements NumberQuery<T> {
        @Override
        public double matches(T t) {
            return n == t.get() ? 1.0 : 0.0;
        }
    }

    // Probably overcomplicated, consider removing in favor of `Range` below instead
    public record Approximate<T extends Amount>(double n, double lrange, double rrange) implements NumberQuery<T> {
        public Approximate(double n, double range) {
            this(n, range, range);
        }

        @Override
        public double matches(T t) {
            double tDouble = t.get();

            double diff = (n - tDouble);

            if (diff == 0.0) {
                return 1.0;
            } else if (diff < 0.0) {
                return max(0.0, diff / (lrange - n) + 1.0);
            } else if (diff > 0.0) {
                return max(0.0, diff / (n - rrange) + 1.0);
            } else {
                return 0.0;
            }
        }
    }

    public record Range<T extends Amount>(double start, double end) implements NumberQuery<T> {
        @Override
        public double matches(T t) {
            double tDouble = t.get();

            return start < tDouble && tDouble < end ? 1.0 : 0.0;
        }
    }

    public record Greater<T extends Amount>(double n) implements NumberQuery<T> {
        @Override
        public double matches(T t) {
            double tDouble = t.get();
            if (tDouble < n) {
                return 0.0;
            }

            return 1.0;
            // return 1 / (1 + (tDouble - n));
        }
    }

    public record Less<T extends Amount>(double n) implements NumberQuery<T> {
        @Override
        public double matches(T t) {
            double tDouble = t.get();
            if (tDouble > n) {
                return 0.0;
            }

            return 1.0;
            // return 1 / (1 + (n - tDouble));
        }
    }

}
