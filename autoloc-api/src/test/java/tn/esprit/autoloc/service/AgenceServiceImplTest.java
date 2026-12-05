package tn.esprit.autoloc.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.IncorrectResultSizeDataAccessException;

import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.domain.RoleEmploye;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.MultipleChoicesException;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.AgenceVehiculeCount;
import tn.esprit.autoloc.repository.IAgenceRepository;

@ExtendWith(MockitoExtension.class)
class AgenceServiceImplTest {

    @Mock
    private IAgenceRepository repository;

    @Mock
    private IEmployeService employeService;

    @InjectMocks
    private AgenceServiceImpl service;

    private Agence agenceValide() {
        Agence agence = new Agence();
        agence.setNom("Agence Ariana");
        agence.setVille("Tunis");
        agence.setAdresse("1 rue Hedi");
        agence.setTelephone("71585874");
        return agence;
    }

    @Test
    void create_devraitEnregistrerUneAgenceValide() {
        Agence agence = agenceValide();
        when(repository.save(agence)).thenReturn(agence);

        assertThat(service.create(agence)).isSameAs(agence);
        verify(repository).save(agence);
    }

    @Test
    void create_devraitRefuserUneAgenceAvecIdentifiant() {
        Agence agence = agenceValide();
        agence.setIdAgence(1L);

        assertThatThrownBy(() -> service.create(agence))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Agence");

        verifyNoInteractions(repository);
    }

    @Test
    void create_devraitRefuserUneAgenceInvalide() {
        Agence agence = agenceValide();
        agence.setVille(" ");

        assertThatThrownBy(() -> service.create(agence))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("invalide");

        verifyNoInteractions(repository);
    }

    @Test
    void findById_devraitLeverUneExceptionSiAbsente() {
        when(repository.findById(42L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(42L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("42");
    }

    @Test
    void update_devraitCopierLesChamps() {
        Agence existante = agenceValide();
        existante.setIdAgence(1L);

        Agence modification = agenceValide();
        modification.setNom("Agence Centre");
        modification.setAdresse("Avenue Habib Bourguiba");

        when(repository.findById(1L)).thenReturn(Optional.of(existante));
        when(repository.save(existante)).thenReturn(existante);

        Agence resultat = service.update(1L, modification);

        assertThat(resultat.getNom()).isEqualTo("Agence Centre");
        assertThat(resultat.getAdresse()).isEqualTo("Avenue Habib Bourguiba");
    }

    @Test
    void hasVehicules_devraitRetournerVraiQuandDesVehiculesSontAffectes() {
        Agence agence = agenceValide();
        agence.getVehicules().add(new Vehicule());
        when(repository.findById(1L)).thenReturn(Optional.of(agence));

        assertThat(service.hasVehicules(1L)).isTrue();
    }

    @Test
    void hasVehicules_devraitRetournerFauxSansVehicule() {
        when(repository.findById(1L)).thenReturn(Optional.of(agenceValide()));

        assertThat(service.hasVehicules(1L)).isFalse();
    }

    @Test
    void deleteById_devraitDetacherLesVehiculesAvantSuppression() {
        Agence agence = agenceValide();
        vehiculeAffecte(agence);
        when(repository.findById(1L)).thenReturn(Optional.of(agence));

        service.deleteById(1L);

        assertThat(agence.getVehicules())
                .allMatch(v -> v.getAgence() == null);
        verify(repository).delete(agence);
    }

    private void vehiculeAffecte(Agence agence) {
        Vehicule vehicule = new Vehicule();
        vehicule.setAgence(agence);
        agence.getVehicules().add(vehicule);
    }

    @Test
    void deleteById_devraitLeverUneExceptionSiAgenceAbsente() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.deleteById(99L))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(repository, never()).delete(any());
    }

    @Test
    void updateAvecEmployes_devraitAjouterLesEmployesEtMettreAJourLEffectif() {
        Agence existante = agenceValide();
        existante.setIdAgence(1L);

        Employe e1 = employe("Nom1");
        Employe e2 = employe("Nom2");

        Agence modification = agenceValide();
        modification.getEmployes().add(e1);
        modification.getEmployes().add(e2);

        when(repository.findById(1L)).thenReturn(Optional.of(existante));
        when(repository.save(existante)).thenReturn(existante);

        Agence resultat = service.updateAvecEmployes(1L, modification);

        assertThat(resultat.getEmployes()).containsExactlyInAnyOrder(e1, e2);
        assertThat(resultat.getEffectif()).isEqualTo(2);
        verify(employeService, times(2)).create(any(Employe.class));
    }

    private Employe employe(String nom) {
        Employe employe = new Employe();
        employe.setNom(nom);
        employe.setPrenom("Prenom");
        employe.setRole(RoleEmploye.AGENT);
        return employe;
    }

    @Test
    void findByNom_devraitRetournerLAgenceTrouvee() {
        Agence agence = agenceValide();
        when(repository.findByNom("Agence Ariana")).thenReturn(Optional.of(agence));

        assertThat(service.findByNom("Agence Ariana")).isSameAs(agence);
    }

    @Test
    void findByNom_devraitLeverUneExceptionSiIntrouvable() {
        when(repository.findByNom("Inconnue")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findByNom("Inconnue"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Inconnue");
    }

    @Test
    void findByNom_devraitLeverUneExceptionSiPlusieursResultats() {
        when(repository.findByNom("Doublon"))
                .thenThrow(new IncorrectResultSizeDataAccessException(1));

        assertThatThrownBy(() -> service.findByNom("Doublon"))
                .isInstanceOf(MultipleChoicesException.class)
                .hasMessageContaining("Doublon");
    }

    @Test
    void findByAdresseContaining_devraitRetournerLesAgencesCorrespondantes() {
        List<Agence> agences = List.of(agenceValide());
        when(repository.findByAdresseContainingIgnoreCase("Hedi")).thenReturn(agences);

        assertThat(service.findByAdresseContaining("Hedi")).isEqualTo(agences);
    }

    @Test
    void findAgencesAvecNombreVehicules_devraitRetournerLesProjections() {
        List<AgenceVehiculeCount> projections = List.of(new AgenceVehiculeCount(1L, "Agence Ariana", 3L));
        when(repository.findAgencesAvecNombreVehicules()).thenReturn(projections);

        assertThat(service.findAgencesAvecNombreVehicules())
                .containsExactly(new AgenceVehiculeCount(1L, "Agence Ariana", 3L));
    }
}
