package tn.esprit.autoloc.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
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

import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IAgenceRepository;

@ExtendWith(MockitoExtension.class)
class BasicAgenceServiceImplTest {

    @Mock
    private IAgenceRepository repository;

    @InjectMocks
    private BasicAgenceServiceImpl service;

    private Agence agenceValide() {
        Agence agence = new Agence();
        agence.setNom("Agence Ariana");
        agence.setVille("Tunis");
        agence.setAdresse("1 rue Hedi");
        return agence;
    }

    @Test
    void create_devraitEnregistrerUneAgenceValide() {
        Agence agence = agenceValide();
        when(repository.save(agence)).thenReturn(agence);

        assertThat(service.create(agence)).isSameAs(agence);
    }

    @Test
    void create_devraitRefuserUnIdentifiantNonNul() {
        Agence agence = agenceValide();
        agence.setIdAgence(3L);

        assertThatThrownBy(() -> service.create(agence))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("id");

        verifyNoInteractions(repository);
    }

    @Test
    void create_devraitRefuserUneAgenceSansNom() {
        Agence agence = agenceValide();
        agence.setNom("");

        assertThatThrownBy(() -> service.create(agence))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("invalide");

        verifyNoInteractions(repository);
    }

    @Test
    void findById_devraitLeverUneExceptionSiAbsente() {
        when(repository.findById(7L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(7L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("7");
    }

    @Test
    void findAll_devraitRetournerLesAgences() {
        when(repository.findAll()).thenReturn(List.of(agenceValide()));

        assertThat(service.findAll()).hasSize(1);
    }

    @Test
    void update_devraitCopierLesChamps() {
        Agence existante = agenceValide();
        Agence modification = agenceValide();
        modification.setVille("Sousse");
        modification.setTelephone("73000000");

        when(repository.findById(2L)).thenReturn(Optional.of(existante));
        when(repository.save(existante)).thenReturn(existante);

        Agence resultat = service.update(2L, modification);

        assertThat(resultat.getVille()).isEqualTo("Sousse");
        assertThat(resultat.getTelephone()).isEqualTo("73000000");
    }

    @Test
    void hasVehicules_devraitDetecterLaPresenceDeVehicules() {
        Agence agence = agenceValide();
        agence.getVehicules().add(new Vehicule());
        when(repository.findById(1L)).thenReturn(Optional.of(agence));

        assertThat(service.hasVehicules(1L)).isTrue();
    }

    @Test
    void deleteById_devraitSupprimerUneAgenceExistante() {
        when(repository.existsById(1L)).thenReturn(true);

        service.deleteById(1L);

        verify(repository).deleteById(1L);
    }

    @Test
    void deleteById_devraitLeverUneExceptionSiAbsente() {
        when(repository.existsById(1L)).thenReturn(false);

        assertThatThrownBy(() -> service.deleteById(1L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void check_devraitRetournerFauxPourUneAgenceNulle() {
        assertThat(service.check(null, true)).isFalse();
    }
}
