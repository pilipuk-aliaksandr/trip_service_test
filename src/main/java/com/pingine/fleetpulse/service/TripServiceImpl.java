package com.pingine.fleetpulse.service;

import com.pingine.fleetpulse.api.dto.TripResponse;
import com.pingine.fleetpulse.api.dto.VehicleResponse;
import com.pingine.fleetpulse.domain.Trip;
import com.pingine.fleetpulse.domain.service.TripService;
import com.pingine.fleetpulse.domain.service.VehicleService;
import com.pingine.fleetpulse.exception.ApplicationException;
import com.pingine.fleetpulse.mapper.TripMapper;
import com.pingine.fleetpulse.persistence.mongo.TelemetryPoint;
import com.pingine.fleetpulse.persistence.mongo.TelemetryRepository;
import com.pingine.fleetpulse.service.trip.TripDetector;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import static com.pingine.fleetpulse.exception.ApplicationExceptionCode.NOT_FOUND_BY_ID;

@Service
@RequiredArgsConstructor
public class TripServiceImpl implements TripService {

    private final TelemetryRepository telemetryRepository;
    private final TripDetector tripDetector;
    private final VehicleService vehicleService;
    private final TripMapper tripMapper;

    @Value("${fleet-pulse.telemetry.fetch-limit}")
    private int TELEMETRY_LIMIT;

    @Override
    public TripResponse getLastTrip(String vehicleId) {
        VehicleResponse vehicle = vehicleService.getById(vehicleId);

        List<TelemetryPoint> points =
                telemetryRepository.findRecentPoints(vehicleId, TELEMETRY_LIMIT);

        List<Trip> trips = tripDetector.detect(points);

        if (trips.isEmpty()) {
            throw ApplicationException.create(NOT_FOUND_BY_ID, vehicleId);
        }

        Trip lastTrip = trips.get(trips.size() - 1);

        return tripMapper.toResponse(lastTrip, vehicle);
    }
}