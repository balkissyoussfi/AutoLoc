package tn.esprit.autoloc.service;

import java.util.List;

import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.repository.AgenceVehiculeCount;

public interface IAgenceService extends IBasicAgenceService {
    Agence updateAvecEmployes(Long id, Agence agence);

    Agence findByNom(String nom);

    List<Agence> findByAdresseContaining(String fragment);

    List<AgenceVehiculeCount> findAgencesAvecNombreVehicules();
}
