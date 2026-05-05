package com.pingine.fleetpulse.persistence.postgres;

import com.pingine.fleetpulse.exception.ApplicationException;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

import static com.pingine.fleetpulse.exception.ApplicationExceptionCode.NOT_FOUND_BY_ID;

@Repository
public interface VehicleRepository extends JpaRepository<VehicleEntity, String> {

    Optional<VehicleEntity> findById(String vehicleId);

    default VehicleEntity findByIdOrElseThrow(String vehicleId) {
        return findById(vehicleId)
                .orElseThrow(() -> ApplicationException.create(NOT_FOUND_BY_ID, vehicleId));
    }
}