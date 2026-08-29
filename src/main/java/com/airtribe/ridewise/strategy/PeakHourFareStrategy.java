package com.airtribe.ridewise.strategy;

import com.airtribe.ridewise.model.Ride;

public class PeakHourFareStrategy
        implements FareStrategy {

    private static final double PEAK_MULTIPLIER = 1.5;

    private final FareStrategy defaultFareStrategy;

    public PeakHourFareStrategy() {
        this.defaultFareStrategy =
                new DefaultFareStrategy();
    }

    @Override
    public double calculateFare(Ride ride) {

        double normalFare =
                defaultFareStrategy.calculateFare(ride);

        return normalFare * PEAK_MULTIPLIER;
    }
}