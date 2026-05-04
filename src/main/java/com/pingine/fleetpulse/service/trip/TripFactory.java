package com.pingine.fleetpulse.service.trip;

import com.pingine.fleetpulse.domain.Trip;
import com.pingine.fleetpulse.persistence.mongo.TelemetryPoint;
import org.springframework.stereotype.Component;
import java.time.ZoneOffset;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class TripFactory {

    public Trip buildTrip(List<TelemetryPoint> segment) {
        TelemetryPoint first = segment.get(0);
        TelemetryPoint last  = segment.get(segment.size() - 1);

        double totalDistanceKm = calcDistance(segment);
        double durationHours   = calcDurationHours(segment);
        double avgSpeedKph     = durationHours > 0
                ? totalDistanceKm / durationHours
                : 0.0;

        List<Trip.TripPoint> tripPoints = segment.stream()
                .map(this::toTripPoint)
                .collect(Collectors.toList());

        return Trip.builder()
                .vehicleId(first.getVehicleId())
                .startedAt(first.getTs().toInstant(ZoneOffset.UTC))
                .endedAt(last.getTs().toInstant(ZoneOffset.UTC))
                .distanceKm(totalDistanceKm)
                .avgSpeedKph(avgSpeedKph)
                .points(tripPoints)
                .build();
    }

    private double calcDistance(List<TelemetryPoint> segment) {
        double total = 0.0;
        for (int i = 1; i < segment.size(); i++) {
            TelemetryPoint prev = segment.get(i - 1);
            TelemetryPoint curr = segment.get(i);
            total += GeoDistance.haversineKm(
                    prev.getLat(), prev.getLon(),
                    curr.getLat(), curr.getLon()
            );
        }
        return total;
    }

    private double calcDurationHours(List<TelemetryPoint> segment) {
        TelemetryPoint first = segment.get(0);
        TelemetryPoint last  = segment.get(segment.size() - 1);
        long seconds = java.time.Duration
                .between(first.getTs(), last.getTs())
                .getSeconds();
        return seconds / 3600.0;
    }

    private Trip.TripPoint toTripPoint(TelemetryPoint p) {
        return Trip.TripPoint.builder()
                .ts(p.getTs().toInstant(ZoneOffset.UTC))
                .lat(p.getLat())
                .lon(p.getLon())
                .speedKph(p.getSpeed())
                .build();
    }
}