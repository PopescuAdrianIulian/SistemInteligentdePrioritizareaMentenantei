package com.data.service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RobotMaintenanceResponse {
    private String robotId;
    private String model;
    private BigDecimal riskScore;
    private String maintenanceUrgency;
}