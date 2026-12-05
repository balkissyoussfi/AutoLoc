package tn.esprit.autoloc.web;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.MultipleChoicesException;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.AgenceVehiculeCount;
import tn.esprit.autoloc.service.IAgenceService;
import tn.esprit.autoloc.service.IContratService;
import tn.esprit.autoloc.service.IVehiculeService;
import tn.esprit.autoloc.web.controller.AgenceController;
import tn.esprit.autoloc.web.controller.ContratController;
import tn.esprit.autoloc.web.controller.VehiculeController;
import tn.esprit.autoloc.web.mapper.AgenceMapperImpl;
import tn.esprit.autoloc.web.mapper.ContratMapperImpl;
import tn.esprit.autoloc.web.mapper.VehiculeMapperImpl;

class RechercheControllerTest {

    private IAgenceService agenceService;
    private IVehiculeService vehiculeService;
    private IContratService contratService;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        agenceService = mock(IAgenceService.class);
        vehiculeService = mock(IVehiculeService.class);
        contratService = mock(IContratService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(
                        new AgenceController(agenceService, new AgenceMapperImpl()),
                        new VehiculeController(vehiculeService, new VehiculeMapperImpl()),
                        new ContratController(contratService, new ContratMapperImpl()))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    private Agence agence() {
        Agence agence = new Agence();
        agence.setIdAgence(4L);
        agence.setNom("Agence Tunis");
        agence.setVille("Tunis");
        agence.setAdresse("1 Rue Hedi");
        agence.setTelephone("71585874");
        return agence;
    }

    private Vehicule vehicule() {
        Vehicule vehicule = new Vehicule();
        vehicule.setIdVehicule(23L);
        vehicule.setImmatriculation("999TU2026");
        vehicule.setMarque("Renault");
        vehicule.setModele("Clio");
        vehicule.setCategorie(CategorieVehicule.CITADINE);
        vehicule.setTarifJournalier(new BigDecimal("45.50"));
        vehicule.setStatut(StatutVehicule.DISPONIBLE);
        return vehicule;
    }

    private Contrat contrat() {
        Contrat contrat = new Contrat();
        contrat.setIdContrat(1L);
        contrat.setDateSignature(LocalDate.of(LocalDate.now().getYear(), 3, 15));
        contrat.setMontantTotal(new BigDecimal("300.00"));
        contrat.setValide(true);
        return contrat;
    }

    @Test
    void findByNom_retourne200AvecLAgence() throws Exception {
        when(agenceService.findByNom("Agence Tunis")).thenReturn(agence());

        mockMvc.perform(get("/agences/recherche/nom/Agence Tunis"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idAgence").value(4))
                .andExpect(jsonPath("$.nom").value("Agence Tunis"));
    }

    @Test
    void findByNom_introuvable_retourne404() throws Exception {
        when(agenceService.findByNom("Inconnue"))
                .thenThrow(new ResourceNotFoundException("Agence", "le nom", "Inconnue"));

        mockMvc.perform(get("/agences/recherche/nom/Inconnue"))
                .andExpect(status().isNotFound());
    }

    @Test
    void findByNom_doublon_retourne409() throws Exception {
        when(agenceService.findByNom("Agence ariana"))
                .thenThrow(new MultipleChoicesException("Plusieurs agences ont le nom : Agence ariana"));

        mockMvc.perform(get("/agences/recherche/nom/Agence ariana"))
                .andExpect(status().isConflict());
    }

    @Test
    void findByAdresse_retourneLaListe() throws Exception {
        when(agenceService.findByAdresseContaining("Hedi")).thenReturn(List.of(agence()));

        mockMvc.perform(get("/agences/recherche/adresse").param("fragment", "Hedi"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].adresse").value("1 Rue Hedi"));
    }

    @Test
    void findAvecNombreVehicules_retourneLesProjections() throws Exception {
        when(agenceService.findAgencesAvecNombreVehicules())
                .thenReturn(List.of(new AgenceVehiculeCount(4L, "Agence Tunis", 2L)));

        mockMvc.perform(get("/agences/avec-vehicules"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idAgence").value(4))
                .andExpect(jsonPath("$[0].nombreVehicules").value(2));
    }

    @Test
    void findMarques_retourneLaListe() throws Exception {
        when(vehiculeService.findMarques()).thenReturn(List.of("Renault", "Toyota"));

        mockMvc.perform(get("/vehicules/marques"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0]").value("Renault"))
                .andExpect(jsonPath("$[1]").value("Toyota"));
    }

    @Test
    void findByImmatriculation_retourne200() throws Exception {
        when(vehiculeService.findByImmatriculation("999TU2026")).thenReturn(vehicule());

        mockMvc.perform(get("/vehicules/recherche/immatriculation/999TU2026"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.immatriculation").value("999TU2026"));
    }

    @Test
    void findByImmatriculation_introuvable_retourne404() throws Exception {
        when(vehiculeService.findByImmatriculation("XX000XX"))
                .thenThrow(new ResourceNotFoundException("Vehicule", "l'immatriculation", "XX000XX"));

        mockMvc.perform(get("/vehicules/recherche/immatriculation/XX000XX"))
                .andExpect(status().isNotFound());
    }

    @Test
    void findByTarifMinimum_retourneLaListe() throws Exception {
        when(vehiculeService.findByTarifJournalierMinimum(new BigDecimal("100")))
                .thenReturn(List.of(vehicule()));

        mockMvc.perform(get("/vehicules/recherche/tarif-minimum/100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    void findByEffectifAgence_retourneLaListe() throws Exception {
        when(vehiculeService.findByEffectifAgenceMinimum(2)).thenReturn(List.of(vehicule()));

        mockMvc.perform(get("/vehicules/recherche/effectif-agence/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    void findTarifSuperieurMoyenne_retourneLaListe() throws Exception {
        when(vehiculeService.findVehiculesTarifSuperieurMoyenne()).thenReturn(List.of(vehicule()));

        mockMvc.perform(get("/vehicules/recherche/tarif-superieur-moyenne"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    void ajouterVehiculeParDefaut_retourne201() throws Exception {
        when(vehiculeService.ajouterVehiculeParDefaut()).thenReturn(vehicule());

        mockMvc.perform(post("/vehicules/defaut"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.immatriculation").value("999TU2026"));

        verify(vehiculeService).ajouterVehiculeParDefaut();
    }

    @Test
    void findAnneeCourante_retourneLaListe() throws Exception {
        when(contratService.findContratsAnneeCourante()).thenReturn(List.of(contrat()));

        mockMvc.perform(get("/contrats/annee-courante"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].idContrat").value(1));
    }
}
