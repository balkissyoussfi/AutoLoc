package tn.esprit.autoloc.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import tn.esprit.autoloc.domain.Equipement;

public record EquipementRequest(
        @NotBlank(message = "Le libellé est obligatoire")
        @Size(max = 100, message = "Le libellé ne doit pas dépasser 100 caractères")
        String libelle) {

    public Equipement toEntity() {
        Equipement e = new Equipement();
        e.setLibelle(libelle);
        return e;
    }
}
