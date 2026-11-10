package com.one_half_men.annotations.matchable;

import com.one_half_men.annotations.TypeMap;

import lombok.AllArgsConstructor;

// Use case:
//
// X wants to find shelters with capacity for 5 or more people
// and preferably with medical staff
//
// ```java
// Query<Shelter> shelter = ShelterQuery.builder()
//     .resources(new SetMatch(Set.of(
//         new Required<>(new Greater<>(HumanCapacity(5)))
//         new Preferred<>(new GenericMatch<>(new MedicalStaff()))
//     )))
// ```
public record TypeMapMatch<T>(TypeMap<T> map) implements Matchable<TypeMap<T>> {
    @SuppressWarnings({ "rawtypes", "unchecked" })
    @Override
    public double match(TypeMap<T> other) {
        double accum = 0.0;

        for (T item : (Iterable<T>) map.stream()::iterator) {
            switch (item) {
                case Item.Prefer prefer -> {
                    accum += prefer.match(other);
                }
                case Item.Require require -> {
                    double value = require.match(other);
                    if (value == 0.0) {
                        return 0.0;
                    }

                    accum += value;
                }
                default -> throw new UnsupportedOperationException(
                        "Tried to match a TypeMap item that wasn't Require or Prefer");

            }
        }

        return accum /= map.size();
    }

    public static sealed interface Item<T> extends Matchable<TypeMap<T>> {
        @AllArgsConstructor
        static sealed class Present<T> implements Item<T> {
            Matchable<T> value;

            @Override
            public double match(TypeMap<T> map) {
                for (T otherItem : (Iterable<T>) map.stream()::iterator) {
                    double v = value.match(otherItem);

                    if (v > 0.0) {
                        return v;
                    }
                }

                return 0.0;
            }
        }

        static sealed class Missing<T> extends Present<T> {
            protected Missing(Matchable<T> value) {
                super(value);
            }

            @Override
            public double match(TypeMap<T> map) {
                return 1.0 - super.match(map);
            }
        }

        static sealed interface Prefer<T> extends Item<T> {
        }

        public static final class Preferred<T> extends Present<T> implements Prefer<T> {
            private Preferred(Matchable<T> value) {
                super(value);
            }

            public static <T> Preferred<T> of(T value) {
                return new Preferred<>(new EqualsMatch<>(value));
            }
        }

        public static final class PreferMissing<T> extends Missing<T> implements Prefer<T> {
            public PreferMissing(Matchable<T> value) {
                super(value);
            }

            public static <T> PreferMissing<T> of(T value) {
                return new PreferMissing<>(new EqualsMatch<>(value));
            }
        }

        static sealed interface Require<T> extends Item<T> {
        }

        public static final class Required<T> extends Present<T> implements Require<T> {
            public Required(Matchable<T> value) {
                super(value);
            }

            public static <T> Required<T> of(T value) {
                return new Required<>(new EqualsMatch<>(value));
            }
        }

        public static final class RequireMissing<T> extends Missing<T> implements Require<T> {
            public RequireMissing(Matchable<T> value) {
                super(value);
            }

            public static <T> RequireMissing<T> of(T value) {
                return new RequireMissing<>(new EqualsMatch<>(value));
            }
        }
    }
}
