package tn.esprit.autoloc.web.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import tn.esprit.autoloc.domain.Maintenance;

public record MaintenanceRequest(
        @NotNull(message = "La date de début est obligatoire")
        LocalDate dateDebut,

        LocalDate dateFin,

        @Size(max = 255, message = "La description ne doit pas dépasser 255 caractères")
        String description) {

    public Maintenance toEntity() {
        Maintenance m = new Maintenance();
        m.setDateDebut(dateDebut);
        m.setDateFin(dateFin);
        m.setDescription(description);
        return m;
    }
}
