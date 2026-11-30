package tn.esprit.autoloc.web.dto;

import java.math.BigDecimal;

import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;

public record VehiculeRequest(String immatriculation, String marque, String modele,
                              CategorieVehicule categorie, BigDecimal tarifJournalier,
                              StatutVehicule statut) {

    public Vehicule toEntity() {
        Vehicule v = new Vehicule();
        v.setImmatriculation(immatriculation);
        v.setMarque(marque);
        v.setModele(modele);
        v.setCategorie(categorie);
        v.setTarifJournalier(tarifJournalier);
        v.setStatut(statut);
        return v;
    }
}