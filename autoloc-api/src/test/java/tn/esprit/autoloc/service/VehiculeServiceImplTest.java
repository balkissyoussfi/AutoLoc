package tn.esprit.autoloc.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import tn.esprit.autoloc.calcul.IOffreStrategy;
import tn.esprit.autoloc.calcul.LongueDureeOffre;
import tn.esprit.autoloc.calcul.StandardOffre;
import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.calcul.WeekendOffre;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.IEquipementRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;

class VehiculeServiceImplTest {

    private IVehiculeRepository vehiculeRepository;
    private IAgenceRepository agenceRepository;
    private IEquipementRepository equipementRepository;
    private VehiculeServiceImpl service;

    @BeforeEach
    void setUp() {
        vehiculeRepository = mock(IVehiculeRepository.class);
        agenceRepository = mock(IAgenceRepository.class);
        equipementRepository = mock(IEquipementRepository.class);

        Map<String, IOffreStrategy> offres = Map.of(
                "standardOffre", new StandardOffre(),
                "weekendOffre", new WeekendOffre(),
                "longueDureeOffre", new LongueDureeOffre());

        service = new VehiculeServiceImpl(vehiculeRepository, offres, agenceRepository, equipementRepository);
    }

    private Vehicule vehiculeValide() {
        Vehicule vehicule = new Vehicule();
        vehicule.setImmatriculation("123456TU96");
        vehicule.setMarque("Toyota");
        vehicule.setModele("Yaris");
        vehicule.setCategorie(CategorieVehicule.CITADINE);
        vehicule.setTarifJournalier(new BigDecimal("100"));
        vehicule.setStatut(StatutVehicule.DISPONIBLE);
        return vehicule;
    }

    @Test
    void create_devraitEnregistrerUnVehiculeValide() {
        Vehicule vehicule = vehiculeValide();
        when(vehiculeRepository.save(vehicule)).thenReturn(vehicule);

        assertThat(service.create(vehicule)).isSameAs(vehicule);
    }

    @Test
    void create_devraitRefuserUnVehiculeSansImmatriculation() {
        Vehicule vehicule = vehiculeValide();
        vehicule.setImmatriculation(" ");

        assertThatThrownBy(() -> service.create(vehicule))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Vehicule");

        verifyNoInteractions(vehiculeRepository);
    }

    @Test
    void findById_devraitLeverUneExceptionSiAbsent() {
        when(vehiculeRepository.findById(5L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(5L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void calculTarif_devraitAppliquerLOffreStandard() {
        double tarif = service.calculTarif(vehiculeValide(), 3, VehiculeOffre.STANDARD);

        assertThat(tarif).isCloseTo(300.0, within(0.001));
    }

    @Test
    void calculTarif_devraitAppliquerLOffreWeekend() {
        double tarif = service.calculTarif(vehiculeValide(), 2, VehiculeOffre.WEEKEND);

        assertThat(tarif).isCloseTo(160.0, within(0.001));
    }

    @Test
    void calculTarif_devraitAppliquerLaRemiseLongueDureeAuDelaDe2000() {
        double tarif = service.calculTarif(vehiculeValide(), 30, VehiculeOffre.LONGUE_DUREE);

        assertThat(tarif).isCloseTo(2137.5, within(0.001));
    }

    @Test
    void calculTarif_devraitNePasAppliquerLaRemiseLongueDureeSous2000() {
        double tarif = service.calculTarif(vehiculeValide(), 10, VehiculeOffre.LONGUE_DUREE);

        assertThat(tarif).isCloseTo(750.0, within(0.001));
    }

    @Test
    void affecterAgence_devraitRattacherLeVehiculeALAgence() {
        Vehicule vehicule = vehiculeValide();
        Agence agence = new Agence();
        when(vehiculeRepository.findById(1L)).thenReturn(Optional.of(vehicule));
        when(agenceRepository.findById(2L)).thenReturn(Optional.of(agence));

        service.affecterAgence(1L, 2L);

        assertThat(vehicule.getAgence()).isSameAs(agence);
    }

    @Test
    void affecterEquipement_devraitAjouterLEquipementAuVehicule() {
        Vehicule vehicule = vehiculeValide();
        Equipement equipement = new Equipement();
        when(vehiculeRepository.findById(1L)).thenReturn(Optional.of(vehicule));
        when(equipementRepository.findById(3L)).thenReturn(Optional.of(equipement));

        service.affecterEquipement(1L, 3L);

        assertThat(vehicule.getEquipements()).contains(equipement);
    }

    @Test
    void desaffecter_devraitRetirerLeVehiculeDeSonAgence() {
        Vehicule vehicule = vehiculeValide();
        vehicule.setAgence(new Agence());
        when(vehiculeRepository.findById(1L)).thenReturn(Optional.of(vehicule));

        service.desaffecter(1L);

        assertThat(vehicule.getAgence()).isNull();
    }

    @Test
    void deleteById_devraitSupprimerUnVehiculeExistant() {
        when(vehiculeRepository.existsById(1L)).thenReturn(true);

        service.deleteById(1L);

        verify(vehiculeRepository).deleteById(1L);
    }

    @Test
    void deleteById_devraitLeverUneExceptionSiAbsent() {
        when(vehiculeRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.deleteById(1L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void update_devraitCopierLesChampsSurLEntiteExistante() {
        Vehicule existant = vehiculeValide();
        Vehicule modification = vehiculeValide();
        modification.setMarque("Renault");
        modification.setModele("Clio");
        modification.setCategorie(CategorieVehicule.BERLINE);
        modification.setTarifJournalier(new BigDecimal("120"));
        modification.setStatut(StatutVehicule.LOUE);
        Agence agence = new Agence();
        modification.setAgence(agence);

        when(vehiculeRepository.findById(1L)).thenReturn(Optional.of(existant));
        when(vehiculeRepository.save(existant)).thenReturn(existant);

        Vehicule resultat = service.update(1L, modification);

        assertThat(resultat.getMarque()).isEqualTo("Renault");
        assertThat(resultat.getModele()).isEqualTo("Clio");
        assertThat(resultat.getCategorie()).isEqualTo(CategorieVehicule.BERLINE);
        assertThat(resultat.getTarifJournalier()).isEqualByComparingTo("120");
        assertThat(resultat.getStatut()).isEqualTo(StatutVehicule.LOUE);
        assertThat(resultat.getAgence()).isSameAs(agence);
    }

    @Test
    void findByTarifJournalierMinimum_devraitRetournerLeResultatDuDepot() {
        List<Vehicule> vehicules = List.of(vehiculeValide());
        when(vehiculeRepository.findByTarifJournalierGreaterThanEqualOrderByTarifJournalierDesc(new BigDecimal("80")))
                .thenReturn(vehicules);

        assertThat(service.findByTarifJournalierMinimum(new BigDecimal("80"))).isEqualTo(vehicules);
    }

    @Test
    void findByImmatriculation_devraitRetournerLeVehiculeTrouve() {
        Vehicule vehicule = vehiculeValide();
        when(vehiculeRepository.findByImmatriculation("123456TU96")).thenReturn(Optional.of(vehicule));

        assertThat(service.findByImmatriculation("123456TU96")).isSameAs(vehicule);
    }

    @Test
    void findByImmatriculation_devraitLeverUneExceptionSiAbsent() {
        when(vehiculeRepository.findByImmatriculation("XX000XX")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findByImmatriculation("XX000XX"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("XX000XX");
    }

    @Test
    void findByEffectifAgenceMinimum_devraitRetournerLeResultatDuDepot() {
        List<Vehicule> vehicules = List.of(vehiculeValide());
        when(vehiculeRepository.findByEffectifAgenceGreaterThanEqual(5)).thenReturn(vehicules);

        assertThat(service.findByEffectifAgenceMinimum(5)).isEqualTo(vehicules);
    }

    @Test
    void findMarques_devraitRetournerLesMarquesDistinctes() {
        when(vehiculeRepository.findMarquesDistinctes()).thenReturn(List.of("Peugeot", "Renault"));

        assertThat(service.findMarques()).containsExactly("Peugeot", "Renault");
    }

    @Test
    void findVehiculesTarifSuperieurMoyenne_devraitRetournerLeResultatDuDepot() {
        List<Vehicule> vehicules = List.of(vehiculeValide());
        when(vehiculeRepository.findByTarifJournalierSuperieurMoyenne()).thenReturn(vehicules);

        assertThat(service.findVehiculesTarifSuperieurMoyenne()).isEqualTo(vehicules);
    }

    @Test
    void ajouterVehiculeParDefaut_devraitUtiliserLaDateDuJourDansLImmatriculation() {
        when(vehiculeRepository.save(any(Vehicule.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Vehicule vehicule = service.ajouterVehiculeParDefaut();

        assertThat(vehicule.getImmatriculation())
                .matches("DEF-\\d{8}-[A-Z0-9]{4}");
        assertThat(vehicule.getMarque()).isEqualTo("Renault");
        assertThat(vehicule.getModele()).isEqualTo("Clio");
        assertThat(vehicule.getCategorie()).isEqualTo(CategorieVehicule.CITADINE);
        assertThat(vehicule.getTarifJournalier()).isEqualByComparingTo("50.00");
        assertThat(vehicule.getStatut()).isEqualTo(StatutVehicule.DISPONIBLE);
        verify(vehiculeRepository).save(vehicule);
    }
}
