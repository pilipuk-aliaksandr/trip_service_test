package com.pingine.fleetpulse.service;

import com.pingine.fleetpulse.api.dto.TripResponse;
import com.pingine.fleetpulse.api.dto.VehicleResponse;
import com.pingine.fleetpulse.domain.Trip;
import com.pingine.fleetpulse.persistence.mongo.TelemetryPoint;
import com.pingine.fleetpulse.persistence.mongo.TelemetryRepository;
import com.pingine.fleetpulse.service.trip.TripDetector;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TripServiceImpl implements TripService {

    private final TelemetryRepository telemetryRepository;
    private final TripDetector tripDetector;
    private final VehicleService vehicleService;

    private static final int TELEMETRY_LIMIT = 2_000;

    @Override
    public TripResponse getLastTrip(String vehicleId) {
        List<TelemetryPoint> points =
                telemetryRepository.findRecentPoints(vehicleId, TELEMETRY_LIMIT);

        List<Trip> trips = tripDetector.detect(points);

        Trip lastTrip = trips.stream()
                .max(Comparator.comparing(Trip::getEndedAt))
                .orElseThrow(() -> new TripNotFoundException(vehicleId));

        VehicleResponse vehicle = vehicleService.getById(vehicleId);

        return toResponse(lastTrip, vehicle);
    }

    private TripResponse toResponse(Trip trip, VehicleResponse vehicle) {

        List<TripResponse.PointDto> points = trip.getPoints().stream()
                .map(p -> TripResponse.PointDto.builder()
                        .ts(p.getTs())
                        .lat(p.getLat())
                        .lon(p.getLon())
                        .speedKph(p.getSpeedKph())
                        .build())
                .collect(java.util.stream.Collectors.toList());

        return TripResponse.builder()
                .vehicle(vehicle)
                .startedAt(trip.getStartedAt())
                .endedAt(trip.getEndedAt())
                .distanceKm(trip.getDistanceKm())
                .avgSpeedKph(trip.getAvgSpeedKph())
                .pointCount(points.size())
                .points(points)
                .build();
    }
}