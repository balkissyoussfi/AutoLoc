package tn.esprit.autoloc.web.dto;

import tn.esprit.autoloc.domain.Equipement;

public record EquipementRequest(String libelle) {

    public Equipement toEntity() {
        Equipement e = new Equipement();
        e.setLibelle(libelle);
        return e;
    }
}