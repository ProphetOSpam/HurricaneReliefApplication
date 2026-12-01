package com.one_half_men.annotations.matchable;

import java.util.function.Function;

import org.junit.jupiter.api.Test;

import com.one_half_men.annotations.IQuery;
import com.one_half_men.annotations.TypeMap;
import com.one_half_men.annotations.matchable.NumberQuery.Amount;
import com.one_half_men.annotations.matchable.NumberQuery.Exact;
import com.one_half_men.annotations.matchable.NumberQuery.Greater;
import com.one_half_men.annotations.matchable.NumberQuery.Less;
import com.one_half_men.annotations.matchable.NumberQuery.Range;
import com.one_half_men.annotations.matchable.TypeMapQuery.Item.PreferMissing;
import com.one_half_men.annotations.matchable.TypeMapQuery.Item.Preferred;
import com.one_half_men.annotations.matchable.TypeMapQuery.Item.RequireMissing;
import com.one_half_men.annotations.matchable.TypeMapQuery.Item.Required;

public class MatchTest {
    public static record Data(double amount) implements Amount {
        public double get() {
            return amount;
        }
    }

    @Test
    void amountTest() {
        Data data = new Data(5.0);

        Function<IQuery<Data>, Boolean> testMatch = (match) -> match.matches(data) > 0.0;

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

        assert new TypeMapQuery<Type>(TypeMap.of(
                Required.of(new Type.One()))).matches(typeSet) > 0.0;

        assert new TypeMapQuery<Type>(TypeMap.of(
                Required.of(new Type.Two()))).matches(typeSet) == 0.0;

        assert new TypeMapQuery<Type>(TypeMap.of(
                Required.of(new Type.One()),
                Required.of(new Type.Two()))).matches(typeSet) == 0.0;

        // -- Preferred --

        assert new TypeMapQuery<Type>(TypeMap.of(
                Preferred.of(new Type.One()))).matches(typeSet) > 0.0;

        assert new TypeMapQuery<Type>(TypeMap.of(
                Preferred.of(new Type.Two()))).matches(typeSet) == 0.0;

        assert new TypeMapQuery<Type>(TypeMap.of(
                Required.of(new Type.One()),
                Preferred.of(new Type.Two()))).matches(typeSet) > 0.0;

        // -- Missing --

        assert new TypeMapQuery<Type>(TypeMap.of(
                RequireMissing.of(new Type.One()))).matches(typeSet) == 0.0;

        assert new TypeMapQuery<Type>(TypeMap.of(
                RequireMissing.of(new Type.Two()))).matches(typeSet) > 0.0;

        assert new TypeMapQuery<Type>(TypeMap.of(
                PreferMissing.of(new Type.One()))).matches(typeSet) == 0.0;

        assert new TypeMapQuery<Type>(TypeMap.of(
                PreferMissing.of(new Type.Two()))).matches(typeSet) > 0.0;
    }

    @Test
    void combined() {
        TypeMap<Type> typeSet = TypeMap.of(new Type.Four(10.0));

        assert new TypeMapQuery<Type>(TypeMap.of(
                Required.of(new Greater<Type.Four>(9.0)))).matches(typeSet) > 0.0;

        assert new TypeMapQuery<Type>(TypeMap.of(
                RequireMissing.of(new Greater<Type.Four>(11.0)))).matches(typeSet) > 0.0;
    }
}
