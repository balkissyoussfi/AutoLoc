package tn.esprit.autoloc.repository;

/**
 * DTO de projection : une agence et son nombre de véhicules.
 */
public record AgenceVehiculeCount(Long idAgence, String nom, Long nombreVehicules) {
}
