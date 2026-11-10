package com.one_half_men.annotations.matchable;

import static java.lang.Double.max;

public sealed interface NumberMatch<T extends NumberMatch.Amount> extends Matchable<T> {
    public static interface Amount {
        public double get();
    }

    public record Ignore<T extends Amount>() implements NumberMatch<T> {
        @Override
        public double match(T t) {
            return 1.0;
        }
    }

    public record Exact<T extends Amount>(double n) implements NumberMatch<T> {
        @Override
        public double match(T t) {
            return n == t.get() ? 1.0 : 0.0;
        }
    }

    // Probably overcomplicated, consider removing in favor of `Range` below instead
    public record Approximate<T extends Amount>(double n, double lrange, double rrange) implements NumberMatch<T> {
        public Approximate(double n, double range) {
            this(n, range, range);
        }

        @Override
        public double match(T t) {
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

    public record Range<T extends Amount>(double start, double end) implements NumberMatch<T> {
        @Override
        public double match(T t) {
            double tDouble = t.get();

            return start < tDouble && tDouble < end ? 1.0 : 0.0;
        }
    }

    public record Greater<T extends Amount>(double n) implements NumberMatch<T> {
        @Override
        public double match(T t) {
            double tDouble = t.get();
            if (tDouble < n) {
                return 0.0;
            }

            return 1.0;
            // return 1 / (1 + (tDouble - n));
        }
    }

    public record Less<T extends Amount>(double n) implements NumberMatch<T> {
        @Override
        public double match(T t) {
            double tDouble = t.get();
            if (tDouble > n) {
                return 0.0;
            }

            return 1.0;
            // return 1 / (1 + (n - tDouble));
        }
    }

}
