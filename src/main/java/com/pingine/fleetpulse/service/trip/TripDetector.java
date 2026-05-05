package com.pingine.fleetpulse.service.trip;

import com.pingine.fleetpulse.domain.Trip;
import com.pingine.fleetpulse.persistence.mongo.TelemetryPoint;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Splits a stream of telemetry points into completed trips.
 * A trip starts on ignition=true and ends on the next ignition=false.
 */
@Component
@RequiredArgsConstructor
public class TripDetector {

    private final TripFactory tripFactory;

    public List<Trip> detect(List<TelemetryPoint> points) {
        if (points == null || points.isEmpty()) {
            return List.of();
        }

        List<TelemetryPoint> sorted = new ArrayList<>(points);
        sorted.sort(Comparator.comparing(TelemetryPoint::getTs));

        List<TelemetryPoint> unique = new ArrayList<>();
        TelemetryPoint prev = null;

        for (TelemetryPoint current : sorted) {
            if (prev == null || !current.getTs().equals(prev.getTs())) {
                unique.add(current);
            }
            prev = current;
        }

        List<Trip> trips = new ArrayList<>();
        List<TelemetryPoint> segment = new ArrayList<>();
        boolean inTrip = false;

        for (TelemetryPoint point : unique) {
            if (!inTrip) {
                if (point.isIgnition()) {
                    inTrip = true;
                    segment.add(point);
                }
            } else {
                segment.add(point);
                if (!point.isIgnition()) {
                    trips.add(tripFactory.buildTrip(new ArrayList<>(segment)));
                    segment.clear();
                    inTrip = false;
                }
            }
        }

        return trips;
    }
}