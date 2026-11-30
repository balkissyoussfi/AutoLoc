package tn.esprit.autoloc.web.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import tn.esprit.autoloc.domain.Contrat;

public record ContratRequest(LocalDate dateSignature, BigDecimal montantTotal, boolean valide) {

    public Contrat toEntity() {
        Contrat c = new Contrat();
        c.setDateSignature(dateSignature);
        c.setMontantTotal(montantTotal);
        c.setValide(valide);
        return c;
    }
}