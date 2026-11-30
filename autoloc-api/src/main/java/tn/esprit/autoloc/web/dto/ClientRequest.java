package tn.esprit.autoloc.web.dto;

import java.time.LocalDate;

import tn.esprit.autoloc.domain.Client;

public record ClientRequest(String nom, String prenom, String email, String telephone,
                            String numPermis, LocalDate dateInscription) {

    public Client toEntity() {
        Client c = new Client();
        c.setNom(nom);
        c.setPrenom(prenom);
        c.setEmail(email);
        c.setTelephone(telephone);
        c.setNumPermis(numPermis);
        c.setDateInscription(dateInscription);
        return c;
    }
}