package tn.esprit.autoloc.web.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import tn.esprit.autoloc.domain.Agence;

public record AgenceRequest(
        @NotBlank(message = "Le nom de l'agence est obligatoire")
        @Size(max = 100, message = "Le nom ne doit pas dépasser 100 caractères")
        String nom,

        @NotBlank(message = "La ville est obligatoire")
        @Size(max = 50, message = "La ville ne doit pas dépasser 50 caractères")
        String ville,

        @NotBlank(message = "L'adresse est obligatoire")
        @Size(max = 150, message = "L'adresse ne doit pas dépasser 150 caractères")
        String adresse,

        @Size(max = 20, message = "Le téléphone ne doit pas dépasser 20 caractères")
        @Pattern(regexp = "^$|^[0-9+()\\s-]{6,20}$",
                message = "Le téléphone doit contenir entre 6 et 20 chiffres, espaces, +, -, ( ou )")
        String telephone,

        List<@Valid EmployeRequest> employes) {

    public Agence toEntity() {
        Agence a = new Agence();
        a.setNom(nom);
        a.setVille(ville);
        a.setAdresse(adresse);
        a.setTelephone(telephone);
        if (employes != null) {
            employes.forEach(e -> a.getEmployes().add(e.toEntity()));
        }
        return a;
    }
}
