package com.data.service.service;

import com.data.service.dto.RobotMaintenanceResponse;
import com.data.service.dto.RobotTelemetryRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class MaintenanceService {

    @Value("${agv.risk.weight.battery}")
    private BigDecimal batteryWeight;

    @Value("${agv.risk.weight.error}")
    private BigDecimal errorWeight;

    @Value("${agv.risk.weight.service}")
    private BigDecimal serviceWeight;

    @Value("${agv.risk.threshold.warning}")
    private BigDecimal warningThreshold;

    @Value("${agv.risk.threshold.critical}")
    private BigDecimal criticalThreshold;

    /**
     * Analizează o listă de date telemetrice de la roboți pentru a identifica pe cei care necesită mentenanță.
     * Metoda calculează un scor de risc pentru fiecare robot, îi filtrează pe cei care depășesc un prag de avertizare,
     * și îi sortează în ordine descrescătoare a scorului de risc.
     *
     * @param telemetryData O listă de obiecte {@link RobotTelemetryRequest} care conțin datele telemetrice.
     * @return O listă de obiecte {@link RobotMaintenanceResponse}, sortată descrescător după scorul de risc,
     *         reprezentând roboții care necesită atenție.
     */
    public List<RobotMaintenanceResponse> analyzeFleet(List<RobotTelemetryRequest> telemetryData) {
        return telemetryData.stream()
                .map(this::calculateRiskAndUrgency)
                // Folosim compareTo: returnează 1 dacă e mai mare, 0 dacă e egal, -1 dacă e mai mic
                .filter(response -> response.getRiskScore().compareTo(warningThreshold) > 0)
                // Sortare descrescătoare folosind compareTo
                .sorted((r1, r2) -> r2.getRiskScore().compareTo(r1.getRiskScore()))
                .collect(Collectors.toList());
    }

    /**
     * Calculează scorul de risc și determină urgența mentenanței pentru un singur robot.
     * Scorul de risc este calculat pe baza ciclurilor bateriei, ratei de eroare și a zilelor de la ultimul service,
     * folosind ponderi configurabile. Urgența este setată ca "IMMEDIATE" dacă scorul depășește un prag critic,
     * altfel este "SCHEDULED".
     *
     * @param robot Obiectul {@link RobotTelemetryRequest} care conține datele telemetrice ale robotului.
     * @return Un obiect {@link RobotMaintenanceResponse} cu ID-ul robotului, modelul, scorul de risc calculat și urgența.
     */
    private RobotMaintenanceResponse calculateRiskAndUrgency(RobotTelemetryRequest robot) {

        // Convertim tipurile int în BigDecimal pentru calcule
        BigDecimal batteryCycles = BigDecimal.valueOf(robot.getBatteryCycles());
        BigDecimal lastServiceDays = BigDecimal.valueOf(robot.getLastServiceDays());

        // Formula: (BatteryCycles * 0.3) + (ErrorRate * 0.5) + (LastServiceDays * 0.2)
        BigDecimal riskScore = batteryCycles.multiply(batteryWeight)
                .add(robot.getErrorRate().multiply(errorWeight))
                .add(lastServiceDays.multiply(serviceWeight))
                // Rotunjim la 2 zecimale, echivalentul matematic corect (HALF_UP = de la .5 in sus rotunjeste la urmatorul)
                .setScale(2, RoundingMode.HALF_UP);


        // Determinăm Urgența
        String urgency;
        if (riskScore.compareTo(criticalThreshold) > 0) {
            urgency = "IMMEDIATE";
            log.warn("ALERTA DATA HEALTH: Robotul {} (Model: {}) a atins un scor critic de {}. Rata de eroare: {}%",
                    robot.getRobotId(), robot.getModel(), riskScore, robot.getErrorRate());
        } else {
            urgency = "SCHEDULED";
        }


        return new RobotMaintenanceResponse(
                robot.getRobotId(),
                robot.getModel(),
                riskScore,
                urgency
        );
    }
}