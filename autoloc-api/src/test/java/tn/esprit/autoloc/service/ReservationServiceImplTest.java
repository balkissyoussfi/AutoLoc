package tn.esprit.autoloc.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IReservationRepository;

@ExtendWith(MockitoExtension.class)
class ReservationServiceImplTest {

    @Mock
    private IReservationRepository repository;

    @InjectMocks
    private ReservationServiceImpl service;

    private Reservation reservationValide() {
        Reservation reservation = new Reservation();
        reservation.setDateDebut(LocalDate.of(2026, 4, 1));
        reservation.setDateFin(LocalDate.of(2026, 4, 5));
        reservation.setStatut(StatutReservation.EN_ATTENTE);
        return reservation;
    }

    @Test
    void create_devraitEnregistrerUneReservationValide() {
        Reservation reservation = reservationValide();
        when(repository.save(reservation)).thenReturn(reservation);

        assertThat(service.create(reservation)).isSameAs(reservation);
    }

    @Test
    void create_devraitRefuserUneReservationSansStatut() {
        Reservation reservation = reservationValide();
        reservation.setStatut(null);

        assertThatThrownBy(() -> service.create(reservation))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Reservation");

        verifyNoInteractions(repository);
    }

    @Test
    void create_devraitRefuserUnIdentifiantDejaPresent() {
        Reservation reservation = reservationValide();
        reservation.setIdReservation(10L);

        assertThatThrownBy(() -> service.create(reservation))
                .isInstanceOf(IllegalArgumentException.class);

        verifyNoInteractions(repository);
    }

    @Test
    void findById_devraitLeverUneExceptionSiAbsente() {
        when(repository.findById(10L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(10L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void update_devraitCopierLesChampsEtLesAssociations() {
        Reservation existante = reservationValide();

        Vehicule vehicule = new Vehicule();
        Client client = new Client();
        Contrat contrat = new Contrat();

        Reservation modification = reservationValide();
        modification.setDateFin(LocalDate.of(2026, 4, 7));
        modification.setStatut(StatutReservation.CONFIRMEE);
        modification.setVehicule(vehicule);
        modification.setClient(client);
        modification.setContrat(contrat);

        when(repository.findById(1L)).thenReturn(Optional.of(existante));
        when(repository.save(existante)).thenReturn(existante);

        Reservation resultat = service.update(1L, modification);

        assertThat(resultat.getDateFin()).isEqualTo(LocalDate.of(2026, 4, 7));
        assertThat(resultat.getStatut()).isEqualTo(StatutReservation.CONFIRMEE);
        assertThat(resultat.getVehicule()).isSameAs(vehicule);
        assertThat(resultat.getClient()).isSameAs(client);
        assertThat(resultat.getContrat()).isSameAs(contrat);
    }

    @Test
    void update_devraitRefuserUneReservationInvalide() {
        Reservation existante = reservationValide();
        Reservation modification = reservationValide();
        modification.setDateFin(null);

        when(repository.findById(1L)).thenReturn(Optional.of(existante));

        assertThatThrownBy(() -> service.update(1L, modification))
                .isInstanceOf(IllegalArgumentException.class);

        verify(repository, never()).save(existante);
    }

    @Test
    void deleteById_devraitSupprimerUneReservationExistante() {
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
}
