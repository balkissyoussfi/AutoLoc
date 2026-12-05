package tn.esprit.autoloc.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IContratRepository;

@ExtendWith(MockitoExtension.class)
class ContratServiceImplTest {

    @Mock
    private IContratRepository repository;

    @InjectMocks
    private ContratServiceImpl service;

    private Contrat contratValide() {
        Contrat contrat = new Contrat();
        contrat.setDateSignature(LocalDate.of(2026, 2, 1));
        contrat.setMontantTotal(new BigDecimal("750.00"));
        return contrat;
    }

    @Test
    void create_devraitEnregistrerUnContratValide() {
        Contrat contrat = contratValide();
        when(repository.save(contrat)).thenReturn(contrat);

        assertThat(service.create(contrat)).isSameAs(contrat);
    }

    @Test
    void create_devraitRefuserUnContratSansMontant() {
        Contrat contrat = contratValide();
        contrat.setMontantTotal(null);

        assertThatThrownBy(() -> service.create(contrat))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Contrat");

        verifyNoInteractions(repository);
    }

    @Test
    void create_devraitRefuserUnIdentifiantDejaPresent() {
        Contrat contrat = contratValide();
        contrat.setIdContrat(5L);

        assertThatThrownBy(() -> service.create(contrat))
                .isInstanceOf(IllegalArgumentException.class);

        verifyNoInteractions(repository);
    }

    @Test
    void findById_devraitLeverUneExceptionSiAbsent() {
        when(repository.findById(9L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(9L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void update_devraitCopierLesChamps() {
        Contrat existant = contratValide();
        Contrat modification = contratValide();
        modification.setMontantTotal(new BigDecimal("900.00"));
        modification.setValide(true);

        when(repository.findById(1L)).thenReturn(Optional.of(existant));
        when(repository.save(existant)).thenReturn(existant);

        Contrat resultat = service.update(1L, modification);

        assertThat(resultat.getMontantTotal()).isEqualByComparingTo("900.00");
        assertThat(resultat.isValide()).isTrue();
    }

    @Test
    void update_devraitRefuserUnContratInvalide() {
        Contrat existant = contratValide();
        Contrat modification = contratValide();
        modification.setDateSignature(null);

        when(repository.findById(1L)).thenReturn(Optional.of(existant));

        assertThatThrownBy(() -> service.update(1L, modification))
                .isInstanceOf(IllegalArgumentException.class);

        verify(repository, never()).save(existant);
    }

    @Test
    void deleteById_devraitSupprimerUnContratExistant() {
        when(repository.existsById(1L)).thenReturn(true);

        service.deleteById(1L);

        verify(repository).deleteById(1L);
    }

    @Test
    void findContratsAnneeCourante_devraitInterrogerLAnneeEnCours() {
        int annee = LocalDate.now().getYear();
        List<Contrat> contrats = List.of(contratValide());
        when(repository.findByDateSignatureBetween(
                LocalDate.of(annee, 1, 1), LocalDate.of(annee, 12, 31)))
                .thenReturn(contrats);

        assertThat(service.findContratsAnneeCourante()).isEqualTo(contrats);
    }

    @Test
    void deleteById_devraitLeverUneExceptionSiAbsent() {
        when(repository.existsById(1L)).thenReturn(false);

        assertThatThrownBy(() -> service.deleteById(1L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
