package com.one_half_men.app.shelter;

import java.util.Set;
import java.util.stream.Collectors;

import com.one_half_men.app.ToText;
import com.one_half_men.app.being.Species;

import io.avaje.jsonb.Json;
import lombok.Data;
import lombok.NonNull;

@Json
@Json.SubType(type = Resource.AllowedPets.class)
@Json.SubType(type = Resource.AnimalCapacity.class)
@Json.SubType(type = Resource.HumanCapacity.class)
@Json.SubType(type = Resource.MedicalStaff.class)
@Json.SubType(type = Resource.WheelchairAccessible.class)
@Json.SubType(type = Resource.Custom.class)
public sealed interface Resource extends ToText {
    @Data
    public static final class AllowedPets implements Resource {
        @NonNull
        Set<Species> pets;

        @Override
        public String toText() {
            return pets.stream().map(species -> species.getValue()).collect(Collectors.joining());
        }
    }

    public static interface Capacity {
        /**
         * Changes the value. If not in range, retains the original value
         * 
         * @return Whether the set value was in range or not
         */
        public boolean change(int value);

        /**
         * @return The remaining spots left
         */
        public int remaining();
    }

    @Json
    @Data
    public static final class AnimalCapacity implements Resource, Capacity {
        int current;
        int max;

        public AnimalCapacity(int max, int current) {
            this.max = max;
            this.current = current;
        }

        public AnimalCapacity(int max) {
            this(max, 0);
        }

        @Override
        public boolean change(int value) {
            int newCurrent = current + value;
            if (0 <= newCurrent && newCurrent <= max) {
                current = newCurrent;
                return true;
            }

            return false;
        }

        @Override
        public int remaining() {
            return max - current;
        }

        @Override
        public String toText() {
            return String.format("Animal Capacity: %d", remaining());
        }
    }

    @Json
    @Data
    public static final class HumanCapacity implements Resource, Capacity {
        int current;
        int max;

        public HumanCapacity(int max, int current) {
            this.max = max;
            this.current = current;
        }

        public HumanCapacity(int max) {
            this(max, 0);
        }

        @Override
        public boolean change(int value) {
            int newCurrent = current + value;
            if (0 < newCurrent && newCurrent <= max) {
                current = newCurrent;
                return true;
            }

            return false;
        }

        @Override
        public int remaining() {
            return max - current;
        }

        @Override
        public String toText() {
            return String.format("Human Capacity: %d", remaining());
        }
    }

    @Json
    @Data
    public static final class MedicalStaff implements Resource {
        @Override
        public String toText() {
            return String.valueOf("Medical Staff");
        }
    }

    @Json
    @Data
    public static final class WheelchairAccessible implements Resource {
        @Override
        public String toText() {
            return String.valueOf("Wheelchair Accessible");
        }
    }

    @Json
    @Data
    public static final class Custom implements Resource {
        @NonNull
        String value;

        @Override
        public String toText() {
            return value;
        }
    }
}
