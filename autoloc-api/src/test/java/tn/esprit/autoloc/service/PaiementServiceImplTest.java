package tn.esprit.autoloc.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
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

import tn.esprit.autoloc.domain.ModePaiement;
import tn.esprit.autoloc.domain.Paiement;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IPaiementRepository;

@ExtendWith(MockitoExtension.class)
class PaiementServiceImplTest {

    @Mock
    private IPaiementRepository repository;

    @InjectMocks
    private PaiementServiceImpl service;

    private Paiement paiement() {
        Paiement paiement = new Paiement();
        paiement.setMontant(new BigDecimal("250.00"));
        paiement.setDatePaiement(LocalDate.of(2026, 3, 5));
        paiement.setModePaiement(ModePaiement.CARTE);
        return paiement;
    }

    @Test
    void findById_devraitRetournerLePaiement() {
        Paiement paiement = paiement();
        when(repository.findById(1L)).thenReturn(Optional.of(paiement));

        assertThat(service.findById(1L)).isSameAs(paiement);
    }

    @Test
    void findById_devraitLeverUneExceptionSiAbsent() {
        when(repository.findById(12L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(12L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("12");
    }

    @Test
    void findAll_devraitRetournerLesPaiements() {
        when(repository.findAll()).thenReturn(List.of(paiement(), paiement()));

        assertThat(service.findAll()).hasSize(2);
    }
}
