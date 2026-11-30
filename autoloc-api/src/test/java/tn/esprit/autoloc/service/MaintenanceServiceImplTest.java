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

import tn.esprit.autoloc.domain.Maintenance;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IMaintenanceRepository;

@ExtendWith(MockitoExtension.class)
class MaintenanceServiceImplTest {

    @Mock
    private IMaintenanceRepository repository;

    @InjectMocks
    private MaintenanceServiceImpl service;

    private Maintenance maintenanceValide() {
        Maintenance maintenance = new Maintenance();
        maintenance.setDateDebut(LocalDate.of(2026, 3, 1));
        maintenance.setDescription("Vidange");
        return maintenance;
    }

    @Test
    void create_devraitEnregistrerUneMaintenanceValide() {
        Maintenance maintenance = maintenanceValide();
        when(repository.save(maintenance)).thenReturn(maintenance);

        assertThat(service.create(maintenance)).isSameAs(maintenance);
    }

    @Test
    void create_devraitRefuserUneMaintenanceSansDateDeDebut() {
        Maintenance maintenance = new Maintenance();
        maintenance.setDescription("Sans date");

        assertThatThrownBy(() -> service.create(maintenance))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Maintenance");

        verifyNoInteractions(repository);
    }

    @Test
    void create_devraitRefuserUnIdentifiantDejaPresent() {
        Maintenance maintenance = maintenanceValide();
        maintenance.setIdMaintenance(6L);

        assertThatThrownBy(() -> service.create(maintenance))
                .isInstanceOf(IllegalArgumentException.class);

        verifyNoInteractions(repository);
    }

    @Test
    void findById_devraitLeverUneExceptionSiAbsente() {
        when(repository.findById(6L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(6L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void update_devraitCopierLesChamps() {
        Maintenance existante = maintenanceValide();
        Vehicule vehicule = new Vehicule();

        Maintenance modification = maintenanceValide();
        modification.setDateFin(LocalDate.of(2026, 3, 2));
        modification.setDescription("Revision complete");
        modification.setVehicule(vehicule);

        when(repository.findById(1L)).thenReturn(Optional.of(existante));
        when(repository.save(existante)).thenReturn(existante);

        Maintenance resultat = service.update(1L, modification);

        assertThat(resultat.getDateFin()).isEqualTo(LocalDate.of(2026, 3, 2));
        assertThat(resultat.getDescription()).isEqualTo("Revision complete");
        assertThat(resultat.getVehicule()).isSameAs(vehicule);
    }

    @Test
    void update_devraitRefuserUneMaintenanceInvalide() {
        Maintenance existante = maintenanceValide();
        Maintenance modification = maintenanceValide();
        modification.setDateDebut(null);

        when(repository.findById(1L)).thenReturn(Optional.of(existante));

        assertThatThrownBy(() -> service.update(1L, modification))
                .isInstanceOf(IllegalArgumentException.class);

        verify(repository, never()).save(existante);
    }

    @Test
    void deleteById_devraitSupprimerUneMaintenanceExistante() {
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
