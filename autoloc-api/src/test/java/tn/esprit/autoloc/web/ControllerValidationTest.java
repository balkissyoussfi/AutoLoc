package tn.esprit.autoloc.web;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.service.IAgenceService;
import tn.esprit.autoloc.service.IVehiculeService;
import tn.esprit.autoloc.web.controller.AgenceController;
import tn.esprit.autoloc.web.controller.VehiculeController;
import tn.esprit.autoloc.web.mapper.AgenceMapperImpl;
import tn.esprit.autoloc.web.mapper.VehiculeMapperImpl;

class ControllerValidationTest {

    private static final String VEHICULE_INVALIDE = """
            {
              "immatriculation": "",
              "marque": "",
              "modele": "",
              "categorie": null,
              "tarifJournalier": -10,
              "statut": null
            }
            """;

    private static final String VEHICULE_VALIDE = """
            {
              "immatriculation": "123TU4567",
              "marque": "Peugeot",
              "modele": "208",
              "categorie": "CITADINE",
              "tarifJournalier": 50.00,
              "statut": "DISPONIBLE"
            }
            """;

    private IVehiculeService vehiculeService;
    private IAgenceService agenceService;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        vehiculeService = mock(IVehiculeService.class);
        agenceService = mock(IAgenceService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(
                        new VehiculeController(vehiculeService, new VehiculeMapperImpl()),
                        new AgenceController(agenceService, new AgenceMapperImpl()))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void createVehicule_invalide_retourne400AvecLesMessages() throws Exception {
        mockMvc.perform(post("/vehicules")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VEHICULE_INVALIDE))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(containsString("400")))
                .andExpect(content().string(containsString("L'immatriculation est obligatoire")))
                .andExpect(content().string(containsString("Le tarif journalier doit être strictement positif")));

        verifyNoInteractions(vehiculeService);
    }

    @Test
    void updateVehicule_invalide_retourne400() throws Exception {
        mockMvc.perform(put("/vehicules/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VEHICULE_INVALIDE))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(containsString("La marque est obligatoire")));

        verifyNoInteractions(vehiculeService);
    }

    @Test
    void createVehicule_valide_retourne201() throws Exception {
        Vehicule cree = new Vehicule();
        cree.setIdVehicule(1L);
        cree.setImmatriculation("123TU4567");
        cree.setMarque("Peugeot");
        cree.setModele("208");
        cree.setTarifJournalier(new BigDecimal("50.00"));
        when(vehiculeService.create(any(Vehicule.class))).thenReturn(cree);

        mockMvc.perform(post("/vehicules")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VEHICULE_VALIDE))
                .andExpect(status().isCreated());
    }

    @Test
    void createAgence_invalide_retourne400() throws Exception {
        mockMvc.perform(post("/agences")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nom\":\"\",\"ville\":\"\",\"adresse\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(containsString("Le nom de l'agence est obligatoire")))
                .andExpect(content().string(containsString("La ville est obligatoire")))
                .andExpect(content().string(containsString("L'adresse est obligatoire")));

        verifyNoInteractions(agenceService);
    }

    @Test
    void createAgence_valide_retourne201() throws Exception {
        when(agenceService.create(any(Agence.class))).thenReturn(new Agence());

        mockMvc.perform(post("/agences")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nom": "Agence Tunis",
                                  "ville": "Tunis",
                                  "adresse": "1 rue de la Paix",
                                  "telephone": "71234567"
                                }
                                """))
                .andExpect(status().isCreated());
    }
}
