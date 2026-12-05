package tn.esprit.autoloc.service;

import java.math.BigDecimal;
import java.util.List;

import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Vehicule;

public interface IVehiculeService extends IGenericService<Vehicule, Long> {
    double calculTarif(Vehicule vehicule, int nbJours, VehiculeOffre offre);
    void desaffecter(Long idVehicule);
    void affecterAgence(Long idVehicule, Long idAgence);
    void affecterEquipement(Long idVehicule, Long idEquipement);

    List<Vehicule> findByTarifJournalierMinimum(BigDecimal tarif);

    Vehicule findByImmatriculation(String immatriculation);

    List<Vehicule> findByEffectifAgenceMinimum(Integer effectif);

    List<String> findMarques();

    List<Vehicule> findVehiculesTarifSuperieurMoyenne();

    Vehicule ajouterVehiculeParDefaut();
}
