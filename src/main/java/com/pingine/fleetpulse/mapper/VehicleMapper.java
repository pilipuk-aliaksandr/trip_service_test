package com.pingine.fleetpulse.mapper;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pingine.fleetpulse.api.dto.VehicleResponse;
import com.pingine.fleetpulse.persistence.postgres.VehicleEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Component
public class VehicleMapper {

    private final ObjectMapper objectMapper;

    public VehicleResponse toResponse(VehicleEntity entity) {
        String driverName = entity.getDriver() != null ? entity.getDriver().getFullName() : null;
        return VehicleResponse.builder()
                .id(entity.getId())
                .licensePlate(entity.getLicensePlate())
                .model(entity.getModel())
                .vin(entity.getVin())
                .driverName(driverName)
                .build();
    }
}