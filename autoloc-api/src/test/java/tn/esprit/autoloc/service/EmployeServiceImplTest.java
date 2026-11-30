package tn.esprit.autoloc.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.domain.RoleEmploye;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IEmployeRepository;

@ExtendWith(MockitoExtension.class)
class EmployeServiceImplTest {

    @Mock
    private IEmployeRepository repository;

    @InjectMocks
    private EmployeServiceImpl service;

    private Employe employeValide() {
        Employe employe = new Employe();
        employe.setNom("Youssfi");
        employe.setPrenom("Balkiss");
        employe.setRole(RoleEmploye.MANAGER);
        return employe;
    }

    @Test
    void create_devraitEnregistrerUnEmployeValide() {
        Employe employe = employeValide();
        when(repository.save(employe)).thenReturn(employe);

        assertThat(service.create(employe)).isSameAs(employe);
    }

    @Test
    void create_devraitRefuserUnEmployeSansRole() {
        Employe employe = employeValide();
        employe.setRole(null);

        assertThatThrownBy(() -> service.create(employe))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Employe");

        verifyNoInteractions(repository);
    }

    @Test
    void create_devraitRefuserUnIdentifiantDejaPresent() {
        Employe employe = employeValide();
        employe.setIdEmploye(2L);

        assertThatThrownBy(() -> service.create(employe))
                .isInstanceOf(IllegalArgumentException.class);

        verifyNoInteractions(repository);
    }

    @Test
    void findById_devraitLeverUneExceptionSiAbsent() {
        when(repository.findById(8L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(8L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("8");
    }

    @Test
    void update_devraitCopierLesChamps() {
        Employe existant = employeValide();
        Agence agence = new Agence();
        agence.setNom("Agence Centre");

        Employe modification = employeValide();
        modification.setPrenom("Nouveau");
        modification.setRole(RoleEmploye.AGENT);
        modification.setAgence(agence);

        when(repository.findById(1L)).thenReturn(Optional.of(existant));
        when(repository.save(existant)).thenReturn(existant);

        Employe resultat = service.update(1L, modification);

        assertThat(resultat.getPrenom()).isEqualTo("Nouveau");
        assertThat(resultat.getRole()).isEqualTo(RoleEmploye.AGENT);
        assertThat(resultat.getAgence()).isSameAs(agence);
    }

    @Test
    void update_devraitRefuserUnEmployeInvalide() {
        Employe existant = employeValide();
        Employe modification = employeValide();
        modification.setNom(null);

        when(repository.findById(1L)).thenReturn(Optional.of(existant));

        assertThatThrownBy(() -> service.update(1L, modification))
                .isInstanceOf(IllegalArgumentException.class);

        verify(repository, never()).save(existant);
    }

    @Test
    void deleteById_devraitSupprimerUnEmployeExistant() {
        when(repository.existsById(1L)).thenReturn(true);

        service.deleteById(1L);

        verify(repository).deleteById(1L);
    }

    @Test
    void deleteById_devraitLeverUneExceptionSiAbsent() {
        when(repository.existsById(1L)).thenReturn(false);

        assertThatThrownBy(() -> service.deleteById(1L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
