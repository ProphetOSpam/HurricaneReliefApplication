package com.one_half_men.app.shelter;

import java.util.Set;

import com.one_half_men.annotations.matchable.NumberMatch.Amount;
import com.one_half_men.app.being.Species;

import io.avaje.jsonb.Json;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NonNull;

@Json
@Json.SubType(type = Resource.AllowedPets.class)
@Json.SubType(type = Resource.AnimalCapacity.class)
@Json.SubType(type = Resource.HumanCapacity.class)
@Json.SubType(type = Resource.MedicalStaff.class)
@Json.SubType(type = Resource.WheelchairAccessible.class)
@Json.SubType(type = Resource.Custom.class)
public sealed interface Resource {
    @Data
    public static final class AllowedPets implements Resource {
        @NonNull
        Set<Species> pets;
    }

    @Data
    public static abstract class Capacity implements Amount {
        int current;
        int max;

        public Capacity(int max) {
            this.max = max;
        }

        /**
         * Changes the value. If not in range, retains the original value
         * 
         * @return Whether the set value was in range or not
         */
        public boolean change(int value) {
            int newCurrent = current + value;
            if (0 < newCurrent && newCurrent <= max) {
                current = newCurrent;
                return true;
            }

            return false;
        }

        /**
         * @return The remaining spots left
         */
        public int remaining() {
            return max - current;
        }

        @Override
        public double get() {
            return remaining();
        }
    }

    @Data
    @EqualsAndHashCode(callSuper = true)
    public static final class AnimalCapacity extends Capacity implements Resource {
        public AnimalCapacity(int max) {
            super(max);
        }
    }

    @Data
    @EqualsAndHashCode(callSuper = true)
    public static final class HumanCapacity extends Capacity implements Resource {
        public HumanCapacity(int max) {
            super(max);
        }
    }

    @Data
    public static final class MedicalStaff implements Resource {
    }

    @Data
    public static final class WheelchairAccessible implements Resource {
    }

    @Data
    public static final class Custom implements Resource {
        @NonNull
        String value;
    }
}
