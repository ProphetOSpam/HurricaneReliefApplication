package com.one_half_men.annotations.matchable;

import java.util.Set;
import java.util.function.Function;

import org.junit.jupiter.api.Test;

import com.one_half_men.annotations.TypeMap;
import com.one_half_men.annotations.matchable.NumberMatch.Amount;
import com.one_half_men.annotations.matchable.NumberMatch.Exact;
import com.one_half_men.annotations.matchable.NumberMatch.Greater;
import com.one_half_men.annotations.matchable.NumberMatch.Less;
import com.one_half_men.annotations.matchable.NumberMatch.Range;
import com.one_half_men.annotations.matchable.TypeMapMatch.Item.PreferMissing;
import com.one_half_men.annotations.matchable.TypeMapMatch.Item.Preferred;
import com.one_half_men.annotations.matchable.TypeMapMatch.Item.RequireMissing;
import com.one_half_men.annotations.matchable.TypeMapMatch.Item.Required;

public class MatchTest {
    public static record Data(double amount) implements Amount {
        public double get() {
            return amount;
        }
    }

    @Test
    void amountTest() {
        Data data = new Data(5.0);

        Function<Matchable<Data>, Boolean> testMatch = (match) -> match.match(data) > 0.0;

        assert testMatch.apply(new Less<>(6.0));
        assert !testMatch.apply(new Less<>(4.0));

        assert testMatch.apply(new Greater<>(4.0));
        assert !testMatch.apply(new Greater<>(6.0));

        assert testMatch.apply(new Exact<>(5.0));
        assert !testMatch.apply(new Exact<>(4.0));

        assert testMatch.apply(new Range<>(4.0, 6.0));
        assert !testMatch.apply(new Range<>(6.0, 9.0));
    }

    public static sealed interface Type {
        public static record One() implements Type {
        }

        public static record Two() implements Type {
        }

        public static record Three(String str) implements Type {
        }

        public static record Four(double amount) implements Type, Amount {
            public double get() {
                return amount;
            }
        }

        public static record Five(double amount) implements Type, Amount {
            public double get() {
                return amount;
            }
        }
    }

    @Test
    void mapTest() {
        TypeMap<Type> typeSet = TypeMap.of(new Type.One());

        // -- Required --

        assert new TypeMapMatch<Type>(TypeMap.of(
                Required.of(new Type.One()))).match(typeSet) > 0.0;

        assert new TypeMapMatch<Type>(TypeMap.of(
                Required.of(new Type.Two()))).match(typeSet) == 0.0;

        assert new TypeMapMatch<Type>(TypeMap.of(
                Required.of(new Type.One()),
                Required.of(new Type.Two()))).match(typeSet) == 0.0;

        // -- Preferred --

        assert new TypeMapMatch<Type>(TypeMap.of(
                Preferred.of(new Type.One()))).match(typeSet) > 0.0;

        assert new TypeMapMatch<Type>(TypeMap.of(
                Preferred.of(new Type.Two()))).match(typeSet) == 0.0;

        assert new TypeMapMatch<Type>(TypeMap.of(
                Required.of(new Type.One()),
                Preferred.of(new Type.Two()))).match(typeSet) > 0.0;

        // -- Missing --

        assert new TypeMapMatch<Type>(TypeMap.of(
                RequireMissing.of(new Type.One()))).match(typeSet) == 0.0;

        assert new TypeMapMatch<Type>(TypeMap.of(
                RequireMissing.of(new Type.Two()))).match(typeSet) > 0.0;

        assert new TypeMapMatch<Type>(TypeMap.of(
                PreferMissing.of(new Type.One()))).match(typeSet) == 0.0;

        assert new TypeMapMatch<Type>(TypeMap.of(
                PreferMissing.of(new Type.Two()))).match(typeSet) > 0.0;
    }

    @Test
    void combined() {
        TypeMap<Type> typeSet = TypeMap.of(new Type.Four(10.0));

        assert new TypeMapMatch<Type>(TypeMap.of(
                Required.of(new Greater<Type.Four>(9.0)))).match(typeSet) > 0.0;

        assert new TypeMapMatch<Type>(TypeMap.of(
                RequireMissing.of(new Greater<Type.Four>(11.0)))).match(typeSet) > 0.0;
    }
}
