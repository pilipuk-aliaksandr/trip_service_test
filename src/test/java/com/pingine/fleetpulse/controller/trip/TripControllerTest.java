package com.pingine.fleetpulse.controller.trip;

import com.pingine.fleetpulse.api.TripController;
import com.pingine.fleetpulse.api.dto.TripResponse;
import com.pingine.fleetpulse.api.dto.VehicleResponse;
import com.pingine.fleetpulse.service.TripService;
import com.pingine.fleetpulse.service.VehicleNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import java.time.Instant;
import java.util.List;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TripController.class)
public class TripControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TripService tripService;

    @Test
    void returnsLastTrip() throws Exception {

        String vehicleId = "v1";

        VehicleResponse vehicle = VehicleResponse.builder()
                .id(vehicleId)
                .model("MAN TGX")
                .vin("VIN0001")
                .driverName("John Doe")
                .build();

        TripResponse response = TripResponse.builder()
                .vehicle(vehicle)
                .startedAt(Instant.parse("2026-04-27T08:00:00Z"))
                .endedAt(Instant.parse("2026-04-27T08:30:00Z"))
                .distanceKm(25.5)
                .avgSpeedKph(51.0)
                .pointCount(5)
                .points(List.of())
                .build();

        when(tripService.getLastTrip(vehicleId)).thenReturn(response);

        mockMvc.perform(get("/api/v1/vehicles/{vehicleId}/last-trip", vehicleId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.vehicle.id").value(vehicleId))
                .andExpect(jsonPath("$.vehicle.model").value("MAN TGX"))
                .andExpect(jsonPath("$.distanceKm").value(25.5))
                .andExpect(jsonPath("$.pointCount").value(5));
    }

    @Test
    void returns404WhenVehicleNotFound() throws Exception {

        when(tripService.getLastTrip("unknown"))
                .thenThrow(new VehicleNotFoundException("unknown"));

        mockMvc.perform(get("/api/v1/vehicles/{vehicleId}/last-trip", "unknown"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").exists());
    }
}