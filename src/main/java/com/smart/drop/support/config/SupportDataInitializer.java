package com.smart.drop.support.config;

import com.smart.drop.support.infrastructure.persistence.jpa.entities.AlertEntity;
import com.smart.drop.support.infrastructure.persistence.jpa.entities.IncidentReportEntity;
import com.smart.drop.support.infrastructure.persistence.jpa.entities.SupportTicketEntity;
import com.smart.drop.support.infrastructure.persistence.jpa.repositories.AlertJpaRepository;
import com.smart.drop.support.infrastructure.persistence.jpa.repositories.IncidentReportJpaRepository;
import com.smart.drop.support.infrastructure.persistence.jpa.repositories.SupportTicketJpaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class SupportDataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(SupportDataInitializer.class);

    private final AlertJpaRepository alertRepository;
    private final SupportTicketJpaRepository ticketRepository;
    private final IncidentReportJpaRepository incidentRepository;

    public SupportDataInitializer(
            AlertJpaRepository alertRepository,
            SupportTicketJpaRepository ticketRepository,
            IncidentReportJpaRepository incidentRepository
    ) {
        this.alertRepository = alertRepository;
        this.ticketRepository = ticketRepository;
        this.incidentRepository = incidentRepository;
    }

    @Override
    public void run(String... args) {
        seedAlerts();
        seedTickets();
        seedIncidents();
    }

    private void seedAlerts() {
        if (alertRepository.count() > 0) {
            log.info("[Support Service] Semillero de alertas omitido: Ya existen alertas registradas.");
            return;
        }

        alertRepository.save(createAlert(1, "NIGHT_LEAK", "Alerta de Fuga Nocturna en Cisterna",
                "Descenso volumétrico anómalo de 12 cm/h detectado entre las 02:00 y 04:00 AM.", 3));
        alertRepository.save(createAlert(2, "THERMAL_EXCURSION", "Desviación Térmica Crítica en Lote Pale Ale",
                "Temperatura superó 21.8°C (umbral máx. 20.5°C) por más de 30 minutos continuos.", 1));
        log.info("[Support Service] Sembrado de alertas completado: 2 alertas iniciales.");
    }

    private void seedTickets() {
        if (ticketRepository.count() > 0) {
            return;
        }

        ticketRepository.save(createTicket(1, "Calibración de sensor ultrasónico", "medium",
                "La cisterna reporta un desfase de 3 cm tras mantenimiento de válvula.", "OPEN"));
        ticketRepository.save(createTicket(2, "Ajuste de umbral térmico Fermentador #1", "high",
                "Requerimos bajar alerta térmica a 20.0°C para lote IPA.", "IN_PROGRESS"));
        ticketRepository.save(createTicket(2, "Consulta sobre reporte sanitario SENASA", "low",
                "Verificación de formato mensual de trazabilidad hídrica.", "OPEN"));
        log.info("[Support Service] Sembrado de tickets completado: 3 tickets iniciales.");
    }

    private void seedIncidents() {
        if (incidentRepository.count() > 0) {
            return;
        }

        incidentRepository.save(createIncident(3, "Pérdida de heartbeat en nodo ESP32-04",
                "El dispositivo dejó de emitir paquetes MQTT por más de 15 minutos en sector Sur.", "OPEN"));
        incidentRepository.save(createIncident(3, "Calibración remota de sonda PT100",
                "Reemplazo preventivo de cableado y validación de curva térmica en planta Bohórquez.", "IN_PROGRESS"));
        log.info("[Support Service] Sembrado de incidentes completado: 2 incidentes iniciales.");
    }

    private AlertEntity createAlert(int userId, String type, String title, String description, int hoursAgo) {
        AlertEntity alert = new AlertEntity();
        alert.setUserId(userId);
        alert.setType(type);
        alert.setTitle(title);
        alert.setDescription(description);
        alert.setResolved(false);
        alert.setCreatedAt(LocalDateTime.now().minusHours(hoursAgo));
        return alert;
    }

    private SupportTicketEntity createTicket(int userId, String subject, String priority, String description, String status) {
        SupportTicketEntity ticket = new SupportTicketEntity();
        ticket.setUserId(userId);
        ticket.setSubject(subject);
        ticket.setPriority(priority);
        ticket.setDescription(description);
        ticket.setStatus(status);
        ticket.setCreatedAt(LocalDateTime.now().minusHours(2));
        return ticket;
    }

    private IncidentReportEntity createIncident(int adminId, String title, String description, String status) {
        IncidentReportEntity incident = new IncidentReportEntity();
        incident.setAdminId(adminId);
        incident.setTitle(title);
        incident.setDescription(description);
        incident.setStatus(status);
        incident.setCreatedAt(LocalDateTime.now().minusHours(4));
        return incident;
    }
}
