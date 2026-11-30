package tn.esprit.autoloc.web.dto;

import java.time.LocalDate;

import tn.esprit.autoloc.domain.StatutReservation;

public record ReservationDto(Long idReservation, LocalDate dateDebut, LocalDate dateFin,
                             StatutReservation statut, Long idVehicule, Long idClient,
                             Long idContrat) {
}
