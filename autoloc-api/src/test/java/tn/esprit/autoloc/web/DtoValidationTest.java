package tn.esprit.autoloc.web;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.RoleEmploye;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.web.dto.AgenceRequest;
import tn.esprit.autoloc.web.dto.ClientRequest;
import tn.esprit.autoloc.web.dto.EmployeRequest;
import tn.esprit.autoloc.web.dto.VehiculeRequest;

class DtoValidationTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    private <T> Set<String> messages(T dto) {
        return validator.validate(dto).stream()
                .map(ConstraintViolation::getMessage)
                .collect(Collectors.toSet());
    }

    private VehiculeRequest vehiculeValide() {
        return new VehiculeRequest("123TU4567", "Peugeot", "208",
                CategorieVehicule.CITADINE, new BigDecimal("50.00"), StatutVehicule.DISPONIBLE);
    }

    @Test
    void vehiculeValide_neGenereAucuneViolation() {
        assertThat(messages(vehiculeValide())).isEmpty();
    }

    @Test
    void immatriculationVide_estRejeteeAvecUnMessage() {
        VehiculeRequest request = new VehiculeRequest(" ", "Peugeot", "208",
                CategorieVehicule.CITADINE, new BigDecimal("50.00"), StatutVehicule.DISPONIBLE);

        assertThat(messages(request)).contains("L'immatriculation est obligatoire");
    }

    @Test
    void immatriculationTropCourte_estRejetee() {
        VehiculeRequest request = new VehiculeRequest("12", "Peugeot", "208",
                CategorieVehicule.CITADINE, new BigDecimal("50.00"), StatutVehicule.DISPONIBLE);

        assertThat(messages(request))
                .contains("L'immatriculation doit contenir entre 4 et 20 caractères");
    }

    @Test
    void tarifNegatif_estRejete() {
        VehiculeRequest request = new VehiculeRequest("123TU4567", "Peugeot", "208",
                CategorieVehicule.CITADINE, new BigDecimal("-1"), StatutVehicule.DISPONIBLE);

        assertThat(messages(request))
                .contains("Le tarif journalier doit être strictement positif");
    }

    @Test
    void champsObligatoiresManquants_sontRejetes() {
        assertThat(messages(new VehiculeRequest(null, null, null, null, null, null)))
                .contains("L'immatriculation est obligatoire",
                        "La marque est obligatoire",
                        "Le modèle est obligatoire",
                        "La catégorie est obligatoire",
                        "Le tarif journalier est obligatoire",
                        "Le statut est obligatoire");
    }

    @Test
    void emailInvalide_estRejete() {
        ClientRequest request = new ClientRequest("Ben Ali", "Sami", "pas-un-email",
                "71234567", "P123456", LocalDate.now());

        assertThat(messages(request)).contains("L'email doit être valide");
    }

    @Test
    void dateInscriptionFuture_estRejetee() {
        ClientRequest request = new ClientRequest("Ben Ali", "Sami", "sami@example.com",
                "71234567", "P123456", LocalDate.now().plusDays(1));

        assertThat(messages(request))
                .contains("La date d'inscription ne peut pas être dans le futur");
    }

    @Test
    void agenceSansNom_estRejetee() {
        AgenceRequest request = new AgenceRequest(" ", "Tunis", "1 rue de la Paix",
                "71234567", List.of());

        assertThat(messages(request)).contains("Le nom de l'agence est obligatoire");
    }

    @Test
    void employeDansUneAgence_estValideEnCascade() {
        EmployeRequest employe = new EmployeRequest("", "", null);
        AgenceRequest request = new AgenceRequest("Agence Tunis", "Tunis", "1 rue de la Paix",
                "71234567", List.of(employe));

        assertThat(messages(request))
                .contains("Le nom est obligatoire", "Le prénom est obligatoire", "Le rôle est obligatoire");
    }

    @Test
    void employeValide_neGenereAucuneViolation() {
        EmployeRequest employe = new EmployeRequest("Ben Ali", "Sami", RoleEmploye.AGENT);

        assertThat(messages(employe)).isEmpty();
    }

    @Test
    void telephoneInvalide_estRejete() {
        AgenceRequest request = new AgenceRequest("Agence Tunis", "Tunis", "1 rue de la Paix",
                "abc", List.of());

        assertThat(messages(request)).anyMatch(m -> m.contains("Le téléphone doit contenir"));
    }
}
