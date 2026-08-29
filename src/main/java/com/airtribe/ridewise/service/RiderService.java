package com.airtribe.ridewise.service;

import com.airtribe.ridewise.model.Location;
import com.airtribe.ridewise.model.Rider;
import com.airtribe.ridewise.util.IdGenerator;

import java.util.ArrayList;
import java.util.List;

public class RiderService {

    private final List<Rider> riders = new ArrayList<>();

    public Rider registerRider(
            String name,
            Location location) {

        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Rider name cannot be empty."
            );
        }

        if (location == null) {
            throw new IllegalArgumentException(
                    "Rider location cannot be null."
            );
        }

        Rider rider = new Rider(
                IdGenerator.nextRiderId(),
                name.trim(),
                location
        );

        riders.add(rider);

        return rider;
    }

    public Rider getRiderById(int id) {

        for (Rider rider : riders) {

            if (rider.getId() == id) {
                return rider;
            }
        }

        return null;
    }

    public List<Rider> getAllRiders() {
        return new ArrayList<>(riders);
    }
}