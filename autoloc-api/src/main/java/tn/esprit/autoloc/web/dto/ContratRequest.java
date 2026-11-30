package tn.esprit.autoloc.web.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import tn.esprit.autoloc.domain.Contrat;

public record ContratRequest(
        @NotNull(message = "La date de signature est obligatoire")
        LocalDate dateSignature,

        @NotNull(message = "Le montant total est obligatoire")
        @DecimalMin(value = "0.01", message = "Le montant total doit être strictement positif")
        @Digits(integer = 8, fraction = 2, message = "Le montant total doit avoir au maximum 8 chiffres et 2 décimales")
        BigDecimal montantTotal,

        boolean valide) {

    public Contrat toEntity() {
        Contrat c = new Contrat();
        c.setDateSignature(dateSignature);
        c.setMontantTotal(montantTotal);
        c.setValide(valide);
        return c;
    }
}
