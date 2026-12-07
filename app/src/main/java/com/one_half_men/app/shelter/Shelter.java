package com.one_half_men.app.shelter;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import com.one_half_men.annotations.Query;
import com.one_half_men.app.db.Key;
import com.one_half_men.app.location.Location;
import com.one_half_men.app.models.FeedModel;
import com.one_half_men.app.models.FeedModellable;
import com.one_half_men.app.user.User;

import io.avaje.jsonb.Json;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Json
@ToString
@AllArgsConstructor
@Builder
@Getter
@Query
public class Shelter implements FeedModellable<Shelter> {
    private @Setter Key<User> owner;
    private @Setter String name;
    private @Setter Location location;
    private @Builder.Default Set<Resource> resources = new HashSet<>();

    @Override
    public FeedModel<Shelter> getFeedModel() {
        return FeedModel.<Shelter>builder()
                .isTitle(true)
                .description(Optional.of(name))
                .resources(Optional.of(resources))
                .modelled(this)
                .build();
    }
}
