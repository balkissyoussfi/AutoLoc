package tn.esprit.autoloc.web.dto;

import java.time.LocalDate;

import tn.esprit.autoloc.domain.Maintenance;

public record MaintenanceRequest(LocalDate dateDebut, LocalDate dateFin, String description) {

    public Maintenance toEntity() {
        Maintenance m = new Maintenance();
        m.setDateDebut(dateDebut);
        m.setDateFin(dateFin);
        m.setDescription(description);
        return m;
    }
}