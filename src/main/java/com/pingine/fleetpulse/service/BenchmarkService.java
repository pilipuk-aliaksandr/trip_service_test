package com.pingine.fleetpulse.service;

import com.pingine.fleetpulse.domain.service.TripService;
import com.pingine.fleetpulse.persistence.mongo.TelemetryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class BenchmarkService {
    private final TripService tripService;

    public void runTest(String vehicleId, int iterations) {
        log.info("Starting benchmark for vehicleId: {} with {} iterations", vehicleId, iterations);

        for (int i = 0; i < 50; i++) {
            tripService.getLastTrip(vehicleId);
        }

        long totalTimeNanos = 0;

        for (int i = 0; i < iterations; i++) {
            long start = System.nanoTime();

            tripService.getLastTrip(vehicleId);

            long end = System.nanoTime();
            totalTimeNanos += (end - start);
        }

        long avgNanos = totalTimeNanos / iterations;
        double avgMillis = avgNanos / 1_000_000.0;

        log.info("Average execution time: {} ms", String.format("%.4f", avgMillis));
    }
}