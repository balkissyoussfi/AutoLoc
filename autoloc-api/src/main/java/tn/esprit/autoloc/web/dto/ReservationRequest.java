package tn.esprit.autoloc.web.dto;

import java.time.LocalDate;

import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;

public record ReservationRequest(LocalDate dateDebut, LocalDate dateFin, StatutReservation statut) {

    public Reservation toEntity() {
        Reservation r = new Reservation();
        r.setDateDebut(dateDebut);
        r.setDateFin(dateFin);
        r.setStatut(statut);
        return r;
    }
}