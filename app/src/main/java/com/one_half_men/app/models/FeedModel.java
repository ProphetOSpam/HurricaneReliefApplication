package com.one_half_men.app.models;

import java.util.Set;
import java.util.function.DoubleSupplier;

import com.one_half_men.app.shelter.Resource;
import com.one_half_men.app.user.Specialty;

public record FeedModel(
        String description,
        DoubleSupplier distance,
        Set<Resource> resources,
        Set<Specialty> specialties) {
}
