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

import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IEquipementRepository;

@ExtendWith(MockitoExtension.class)
class EquipementServiceImplTest {

    @Mock
    private IEquipementRepository repository;

    @InjectMocks
    private EquipementServiceImpl service;

    private Equipement equipementValide() {
        Equipement equipement = new Equipement();
        equipement.setLibelle("GPS");
        return equipement;
    }

    @Test
    void create_devraitEnregistrerUnEquipementValide() {
        Equipement equipement = equipementValide();
        when(repository.save(equipement)).thenReturn(equipement);

        assertThat(service.create(equipement)).isSameAs(equipement);
    }

    @Test
    void create_devraitRefuserUnLibelleVide() {
        Equipement equipement = new Equipement();
        equipement.setLibelle("   ");

        assertThatThrownBy(() -> service.create(equipement))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Equipement");

        verifyNoInteractions(repository);
    }

    @Test
    void create_devraitRefuserUnIdentifiantDejaPresent() {
        Equipement equipement = equipementValide();
        equipement.setIdEquipement(4L);

        assertThatThrownBy(() -> service.create(equipement))
                .isInstanceOf(IllegalArgumentException.class);

        verifyNoInteractions(repository);
    }

    @Test
    void findById_devraitLeverUneExceptionSiAbsent() {
        when(repository.findById(4L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(4L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void update_devraitCopierLeLibelle() {
        Equipement existant = equipementValide();
        Equipement modification = new Equipement();
        modification.setLibelle("Siege bebe");

        when(repository.findById(1L)).thenReturn(Optional.of(existant));
        when(repository.save(existant)).thenReturn(existant);

        Equipement resultat = service.update(1L, modification);

        assertThat(resultat.getLibelle()).isEqualTo("Siege bebe");
    }

    @Test
    void update_devraitRefuserUnEquipementInvalide() {
        Equipement existant = equipementValide();
        Equipement modification = new Equipement();
        modification.setLibelle(null);

        when(repository.findById(1L)).thenReturn(Optional.of(existant));

        assertThatThrownBy(() -> service.update(1L, modification))
                .isInstanceOf(IllegalArgumentException.class);

        verify(repository, never()).save(existant);
    }

    @Test
    void deleteById_devraitDetacherLEquipementDesVehicules() {
        Equipement equipement = equipementValide();
        Vehicule vehicule = new Vehicule();
        vehicule.getEquipements().add(equipement);
        equipement.getVehicules().add(vehicule);

        when(repository.findById(1L)).thenReturn(Optional.of(equipement));

        service.deleteById(1L);

        assertThat(vehicule.getEquipements()).doesNotContain(equipement);
        verify(repository).delete(equipement);
    }

    @Test
    void deleteById_devraitLeverUneExceptionSiAbsent() {
        when(repository.findById(77L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.deleteById(77L))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(repository, never()).delete(org.mockito.ArgumentMatchers.any());
    }
}
