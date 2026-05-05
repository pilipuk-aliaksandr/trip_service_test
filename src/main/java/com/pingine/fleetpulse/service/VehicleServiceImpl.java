package com.pingine.fleetpulse.service;

import com.pingine.fleetpulse.api.dto.VehicleResponse;
import com.pingine.fleetpulse.domain.service.VehicleService;
import com.pingine.fleetpulse.mapper.VehicleMapper;
import com.pingine.fleetpulse.persistence.postgres.VehicleEntity;
import com.pingine.fleetpulse.persistence.postgres.VehicleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class VehicleServiceImpl implements VehicleService {

    private final VehicleRepository vehicleRepository;
    private final VehicleMapper vehicleMapper;
    private final VehicleEnrichmentService vehicleEnrichmentService;

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "vehicle", key = "#vehicleId")
    public VehicleResponse getById(String vehicleId) {
        VehicleEntity entity = vehicleRepository.findByIdOrElseThrow(vehicleId);
        return vehicleMapper.toResponse(entity);
    }

    @Override
    @CacheEvict(value = "vehicle", key = "#vehicleId")
    public void refresh(String vehicleId) {
        vehicleEnrichmentService.enrichFromRegistry(vehicleId);
    }
}