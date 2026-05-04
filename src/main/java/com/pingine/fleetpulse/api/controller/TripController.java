package com.pingine.fleetpulse.api.controller;

import com.pingine.fleetpulse.api.dto.TripResponse;
import com.pingine.fleetpulse.domain.service.TripService;
import com.pingine.fleetpulse.service.BenchmarkService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/vehicles")
@RequiredArgsConstructor
@Tag(name = "Trips")
public class TripController {

    private final TripService tripService;
    private final BenchmarkService benchmarkService;

    @GetMapping("/{vehicleId}/last-trip")
    @Operation(summary = "Get the most recent completed trip for a vehicle")
    public TripResponse getLastTrip(@PathVariable String vehicleId) {
        return tripService.getLastTrip(vehicleId);
    }

    @GetMapping("/{vehicleId}/test-speed")
    public String runBenchmark(@PathVariable String vehicleId) {
        benchmarkService.runTest(vehicleId, 1000);
        return "Benchmark finished. Check logs.";
    }
}