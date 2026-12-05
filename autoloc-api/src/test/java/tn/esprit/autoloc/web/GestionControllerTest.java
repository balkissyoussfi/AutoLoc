package tn.esprit.autoloc.web;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.service.IAgenceService;
import tn.esprit.autoloc.service.IContratService;
import tn.esprit.autoloc.service.IVehiculeService;
import tn.esprit.autoloc.web.controller.AgenceController;
import tn.esprit.autoloc.web.controller.ContratController;
import tn.esprit.autoloc.web.controller.VehiculeController;
import tn.esprit.autoloc.web.mapper.AgenceMapperImpl;
import tn.esprit.autoloc.web.mapper.ContratMapperImpl;
import tn.esprit.autoloc.web.mapper.VehiculeMapperImpl;

class GestionControllerTest {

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
        agence.setAdresse("1 rue de la Paix");
        agence.setTelephone("71234567");
        return agence;
    }

    private Vehicule vehicule() {
        Vehicule vehicule = new Vehicule();
        vehicule.setIdVehicule(23L);
        vehicule.setImmatriculation("123TU4567");
        vehicule.setMarque("Peugeot");
        vehicule.setModele("208");
        vehicule.setCategorie(CategorieVehicule.CITADINE);
        vehicule.setTarifJournalier(new BigDecimal("50.00"));
        vehicule.setStatut(StatutVehicule.DISPONIBLE);
        return vehicule;
    }

    private Contrat contrat() {
        Contrat contrat = new Contrat();
        contrat.setIdContrat(7L);
        contrat.setDateSignature(LocalDate.of(2026, 3, 15));
        contrat.setMontantTotal(new BigDecimal("300.00"));
        contrat.setValide(true);
        return contrat;
    }

    private static final String AGENCE_JSON = """
            {
              "nom": "Agence Tunis",
              "ville": "Tunis",
              "adresse": "1 rue de la Paix",
              "telephone": "71234567",
              "employes": []
            }
            """;

    private static final String VEHICULE_JSON = """
            {
              "immatriculation": "123TU4567",
              "marque": "Peugeot",
              "modele": "208",
              "categorie": "CITADINE",
              "tarifJournalier": 50.00,
              "statut": "DISPONIBLE"
            }
            """;

    private static final String CONTRAT_JSON = """
            {
              "dateSignature": "2026-03-15",
              "montantTotal": 300.00,
              "valide": true
            }
            """;

    @Test
    void agence_crud_et_updateAvecEmployes() throws Exception {
        Agence agence = agence();
        when(agenceService.findAll()).thenReturn(List.of(agence));
        when(agenceService.findById(4L)).thenReturn(agence);
        when(agenceService.create(any(Agence.class))).thenReturn(agence);
        when(agenceService.update(eq(4L), any(Agence.class))).thenReturn(agence);
        when(agenceService.updateAvecEmployes(eq(4L), any(Agence.class))).thenReturn(agence);

        mockMvc.perform(get("/agences"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
        mockMvc.perform(get("/agences/4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idAgence").value(4));
        mockMvc.perform(post("/agences").contentType(MediaType.APPLICATION_JSON).content(AGENCE_JSON))
                .andExpect(status().isCreated());
        mockMvc.perform(put("/agences/4").contentType(MediaType.APPLICATION_JSON).content(AGENCE_JSON))
                .andExpect(status().isOk());
        mockMvc.perform(put("/agences/4/employes").contentType(MediaType.APPLICATION_JSON).content(AGENCE_JSON))
                .andExpect(status().isOk());
        mockMvc.perform(delete("/agences/4"))
                .andExpect(status().isNoContent());

        verify(agenceService).deleteById(4L);
    }

    @Test
    void vehicule_crud_et_affectations() throws Exception {
        Vehicule vehicule = vehicule();
        when(vehiculeService.findAll()).thenReturn(List.of(vehicule));
        when(vehiculeService.findById(23L)).thenReturn(vehicule);
        when(vehiculeService.update(eq(23L), any(Vehicule.class))).thenReturn(vehicule);

        mockMvc.perform(get("/vehicules"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
        mockMvc.perform(get("/vehicules/23"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idVehicule").value(23));
        mockMvc.perform(put("/vehicules/23").contentType(MediaType.APPLICATION_JSON).content(VEHICULE_JSON))
                .andExpect(status().isOk());
        mockMvc.perform(delete("/vehicules/23"))
                .andExpect(status().isNoContent());
        mockMvc.perform(put("/vehicules/23/desaffecter"))
                .andExpect(status().isOk());
        mockMvc.perform(put("/vehicules/23/agences/4"))
                .andExpect(status().isOk());
        mockMvc.perform(put("/vehicules/23/equipements/3"))
                .andExpect(status().isOk());

        verify(vehiculeService).deleteById(23L);
        verify(vehiculeService).desaffecter(23L);
        verify(vehiculeService).affecterAgence(23L, 4L);
        verify(vehiculeService).affecterEquipement(23L, 3L);
    }

    @Test
    void contrat_crud() throws Exception {
        Contrat contrat = contrat();
        when(contratService.findAll()).thenReturn(List.of(contrat));
        when(contratService.findById(7L)).thenReturn(contrat);
        when(contratService.create(any(Contrat.class))).thenReturn(contrat);
        when(contratService.update(eq(7L), any(Contrat.class))).thenReturn(contrat);

        mockMvc.perform(get("/contrats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
        mockMvc.perform(get("/contrats/7"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idContrat").value(7));
        mockMvc.perform(post("/contrats").contentType(MediaType.APPLICATION_JSON).content(CONTRAT_JSON))
                .andExpect(status().isCreated());
        mockMvc.perform(put("/contrats/7").contentType(MediaType.APPLICATION_JSON).content(CONTRAT_JSON))
                .andExpect(status().isOk());
        mockMvc.perform(delete("/contrats/7"))
                .andExpect(status().isNoContent());

        verify(contratService).deleteById(7L);
    }
}
