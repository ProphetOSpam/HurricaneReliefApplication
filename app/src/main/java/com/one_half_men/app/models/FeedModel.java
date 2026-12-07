package com.one_half_men.app.models;

import java.util.Optional;
import java.util.Set;
import java.util.function.DoubleSupplier;

import com.one_half_men.app.shelter.Resource;
import com.one_half_men.app.user.Specialty;

import lombok.Builder;

@Builder
public class FeedModel {
    @Builder.Default
    public boolean isTitle = false;

    @Builder.Default
    public Optional<String> description = Optional.empty();

    @Builder.Default
    public DoubleSupplier distance = () -> -1;

    @Builder.Default
    public Optional<Set<Resource>> resources = Optional.empty();;

    @Builder.Default
    public Optional<Set<Specialty>> specialties = Optional.empty();;
}
