package com.pingine.fleetpulse.mapper;

import com.pingine.fleetpulse.api.dto.TripResponse;
import com.pingine.fleetpulse.api.dto.VehicleResponse;
import com.pingine.fleetpulse.domain.Trip;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class TripMapper {

    public TripResponse toResponse(Trip trip, VehicleResponse vehicle) {
        List<TripResponse.PointDto> points = trip.getPoints().stream()
                .map(p -> TripResponse.PointDto.builder()
                        .ts(p.getTs())
                        .lat(p.getLat())
                        .lon(p.getLon())
                        .speedKph(p.getSpeedKph())
                        .build())
                .collect(Collectors.toList());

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