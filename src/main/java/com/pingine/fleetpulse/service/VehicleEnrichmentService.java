package com.pingine.fleetpulse.service;

import com.pingine.fleetpulse.integration.VehicleEnrichment;
import com.pingine.fleetpulse.integration.VehicleRegistryClient;
import com.pingine.fleetpulse.mapper.VehicleMapper;
import com.pingine.fleetpulse.persistence.postgres.VehicleEntity;
import com.pingine.fleetpulse.persistence.postgres.VehicleRepository;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class VehicleEnrichmentService {

    private final VehicleRepository vehicleRepository;
    private final VehicleRegistryClient registryClient;

    @Transactional
    public void enrichFromRegistry(String vehicleId) {
        VehicleEntity entity = vehicleRepository.findByIdOrElseThrow(vehicleId);
        Optional<VehicleEnrichment> enrichment = fetchEnrichmentSafely(vehicleId);
        enrichment.ifPresent(e -> {
            entity.setModel(e.getModel());
            entity.setVin(e.getVin());
            vehicleRepository.save(entity);
        });
    }

    private Optional<VehicleEnrichment> fetchEnrichmentSafely(String vehicleId) {
        try {
            return registryClient.fetchEnrichment(vehicleId);
        } catch (FeignException e) {
            log.warn("Vehicle registry unavailable for {}: {}", vehicleId, e.getMessage());
            return Optional.empty();
        }
    }
}
