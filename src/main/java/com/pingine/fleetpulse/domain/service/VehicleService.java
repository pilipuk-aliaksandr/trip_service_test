package com.pingine.fleetpulse.domain.service;

import com.pingine.fleetpulse.api.dto.VehicleResponse;

public interface VehicleService {
    VehicleResponse getById(String vehicleId);

    void refresh(String vehicleId);
}