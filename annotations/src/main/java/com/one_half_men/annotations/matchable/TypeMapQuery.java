package com.one_half_men.annotations.matchable;

import com.one_half_men.annotations.IQuery;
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
public record TypeMapQuery<T>(TypeMap<T> map) implements IQuery<TypeMap<T>> {
    @SuppressWarnings({ "rawtypes", "unchecked" })
    @Override
    public double matches(TypeMap<T> other) {
        double accum = 0.0;

        for (T item : (Iterable<T>) map.stream()::iterator) {
            switch (item) {
                case Item.Prefer prefer -> {
                    accum += prefer.matches(other);
                }
                case Item.Require require -> {
                    double value = require.matches(other);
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

    public static sealed interface Item<T> extends IQuery<TypeMap<T>> {
        @AllArgsConstructor
        static sealed class Present<T> implements Item<T> {
            IQuery<T> value;

            @Override
            public double matches(TypeMap<T> map) {
                for (T otherItem : (Iterable<T>) map.stream()::iterator) {
                    double v = value.matches(otherItem);

                    if (v > 0.0) {
                        return v;
                    }
                }

                return 0.0;
            }
        }

        static sealed class Missing<T> extends Present<T> {
            protected Missing(IQuery<T> value) {
                super(value);
            }

            @Override
            public double matches(TypeMap<T> map) {
                return 1.0 - super.matches(map);
            }
        }

        static sealed interface Prefer<T> extends Item<T> {
        }

        public static final class Preferred<T> extends Present<T> implements Prefer<T> {
            private Preferred(IQuery<T> value) {
                super(value);
            }

            public static <T> Preferred<T> of(IQuery<T> value) {
                return new Preferred<>(value);
            }

            public static <T> Preferred<T> of(T value) {
                return new Preferred<>(new EqualsQuery<>(value));
            }
        }

        public static final class PreferMissing<T> extends Missing<T> implements Prefer<T> {
            public PreferMissing(IQuery<T> value) {
                super(value);
            }

            public static <T> PreferMissing<T> of(IQuery<T> value) {
                return new PreferMissing<>(value);
            }

            public static <T> PreferMissing<T> of(T value) {
                return new PreferMissing<>(new EqualsQuery<>(value));
            }
        }

        static sealed interface Require<T> extends Item<T> {
        }

        public static final class Required<T> extends Present<T> implements Require<T> {
            public Required(IQuery<T> value) {
                super(value);
            }

            public static <T> Required<T> of(IQuery<T> value) {
                return new Required<>(value);
            }

            public static <T> Required<T> of(T value) {
                return new Required<>(new EqualsQuery<>(value));
            }
        }

        public static final class RequireMissing<T> extends Missing<T> implements Require<T> {
            public RequireMissing(IQuery<T> value) {
                super(value);
            }

            public static <T> RequireMissing<T> of(IQuery<T> value) {
                return new RequireMissing<>(value);
            }

            public static <T> RequireMissing<T> of(T value) {
                return new RequireMissing<>(new EqualsQuery<>(value));
            }
        }
    }
}
