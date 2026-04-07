package com.data.service.controller;

import com.data.service.dto.RobotMaintenanceResponse;
import com.data.service.dto.RobotTelemetryRequest;
import com.data.service.service.MaintenanceService;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/maintenance")
@RequiredArgsConstructor
@Validated
public class MaintenanceController {

    private final MaintenanceService maintenanceService;
    @PostMapping("/analyze")
    public ResponseEntity<List<RobotMaintenanceResponse>> analyzeFleetData(
            @RequestBody
            @Size(min = 1, max = 500, message = "Trebuie să trimiți între 1 și 500 de roboți într-o singură cerere.")
            List<@Valid RobotTelemetryRequest> fleetData) {

        List<RobotMaintenanceResponse> analyzedData = maintenanceService.analyzeFleet(fleetData);

        return ResponseEntity.ok(analyzedData);
    }
}
