package com.data.service.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RobotTelemetryRequest {

    @NotBlank(message = "Robot ID este obligatoriu și nu poate fi gol.")
    private String robotId;

    @NotBlank(message = "Modelul robotului este obligatoriu.")
    private String model;

    @Min(value = 0, message = "Numărul de cicluri ale bateriei nu poate fi negativ.")
    private int batteryCycles;

    @Min(value = 0, message = "Rata de eroare nu poate fi sub 0%.")
    @Max(value = 100, message = "Rata de eroare nu poate depăși 100%.")
    private BigDecimal errorRate;

    @Min(value = 0, message = "Zilele de la ultimul service nu pot fi negative.")
    private int lastServiceDays;
}