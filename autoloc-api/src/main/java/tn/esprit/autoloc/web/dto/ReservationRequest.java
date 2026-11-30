package tn.esprit.autoloc.web.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotNull;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;

public record ReservationRequest(
        @NotNull(message = "La date de début est obligatoire")
        LocalDate dateDebut,

        @NotNull(message = "La date de fin est obligatoire")
        LocalDate dateFin,

        @NotNull(message = "Le statut est obligatoire")
        StatutReservation statut) {

    public Reservation toEntity() {
        Reservation r = new Reservation();
        r.setDateDebut(dateDebut);
        r.setDateFin(dateFin);
        r.setStatut(statut);
        return r;
    }
}
