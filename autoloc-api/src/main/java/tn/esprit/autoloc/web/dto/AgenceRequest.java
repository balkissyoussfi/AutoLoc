package tn.esprit.autoloc.web.dto;

import java.util.List;

import tn.esprit.autoloc.domain.Agence;

public record AgenceRequest(String nom, String ville, String adresse, String telephone,
                            List<EmployeRequest> employes) {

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