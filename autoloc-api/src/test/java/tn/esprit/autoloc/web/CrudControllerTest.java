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

import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.domain.Maintenance;
import tn.esprit.autoloc.domain.ModePaiement;
import tn.esprit.autoloc.domain.Paiement;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.RoleEmploye;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.service.IClientService;
import tn.esprit.autoloc.service.IEmployeService;
import tn.esprit.autoloc.service.IEquipementService;
import tn.esprit.autoloc.service.IMaintenanceService;
import tn.esprit.autoloc.service.IPaiementService;
import tn.esprit.autoloc.service.IReservationService;
import tn.esprit.autoloc.web.controller.ClientController;
import tn.esprit.autoloc.web.controller.EmployeController;
import tn.esprit.autoloc.web.controller.EquipementController;
import tn.esprit.autoloc.web.controller.MaintenanceController;
import tn.esprit.autoloc.web.controller.PaiementController;
import tn.esprit.autoloc.web.controller.ReservationController;
import tn.esprit.autoloc.web.mapper.ClientMapperImpl;
import tn.esprit.autoloc.web.mapper.EmployeMapperImpl;
import tn.esprit.autoloc.web.mapper.EquipementMapperImpl;
import tn.esprit.autoloc.web.mapper.MaintenanceMapperImpl;
import tn.esprit.autoloc.web.mapper.PaiementMapperImpl;
import tn.esprit.autoloc.web.mapper.ReservationMapperImpl;

class CrudControllerTest {

    private IClientService clientService;
    private IEmployeService employeService;
    private IEquipementService equipementService;
    private IMaintenanceService maintenanceService;
    private IPaiementService paiementService;
    private IReservationService reservationService;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        clientService = mock(IClientService.class);
        employeService = mock(IEmployeService.class);
        equipementService = mock(IEquipementService.class);
        maintenanceService = mock(IMaintenanceService.class);
        paiementService = mock(IPaiementService.class);
        reservationService = mock(IReservationService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(
                        new ClientController(clientService, new ClientMapperImpl()),
                        new EmployeController(employeService, new EmployeMapperImpl()),
                        new EquipementController(equipementService, new EquipementMapperImpl()),
                        new MaintenanceController(maintenanceService, new MaintenanceMapperImpl()),
                        new PaiementController(paiementService, new PaiementMapperImpl()),
                        new ReservationController(reservationService, new ReservationMapperImpl()))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    private Client client() {
        Client client = new Client();
        client.setIdClient(1L);
        client.setNom("Ben Ali");
        client.setPrenom("Sami");
        client.setEmail("sami@example.com");
        client.setTelephone("71234567");
        client.setNumPermis("P123456");
        client.setDateInscription(LocalDate.now());
        return client;
    }

    private Employe employe() {
        Employe employe = new Employe();
        employe.setIdEmploye(2L);
        employe.setNom("Ben Ali");
        employe.setPrenom("Sami");
        employe.setRole(RoleEmploye.AGENT);
        return employe;
    }

    private Equipement equipement() {
        Equipement equipement = new Equipement();
        equipement.setIdEquipement(3L);
        equipement.setLibelle("GPS");
        return equipement;
    }

    private Maintenance maintenance() {
        Maintenance maintenance = new Maintenance();
        maintenance.setIdMaintenance(4L);
        maintenance.setDateDebut(LocalDate.of(2026, 1, 10));
        maintenance.setDescription("Vidange");
        return maintenance;
    }

    private Paiement paiement() {
        Paiement paiement = new Paiement();
        paiement.setIdPaiement(5L);
        paiement.setMontant(new BigDecimal("300.00"));
        paiement.setDatePaiement(LocalDate.of(2026, 1, 15));
        paiement.setModePaiement(ModePaiement.CARTE);
        return paiement;
    }

    private Reservation reservation() {
        Reservation reservation = new Reservation();
        reservation.setIdReservation(6L);
        reservation.setDateDebut(LocalDate.of(2026, 2, 1));
        reservation.setDateFin(LocalDate.of(2026, 2, 5));
        reservation.setStatut(StatutReservation.CONFIRMEE);
        return reservation;
    }

    private String clientJson() {
        return """
                {
                  "nom": "Ben Ali",
                  "prenom": "Sami",
                  "email": "sami@example.com",
                  "telephone": "71234567",
                  "numPermis": "P123456",
                  "dateInscription": "%s"
                }
                """.formatted(LocalDate.now());
    }

    @Test
    void client_findAll_findById_create_update_delete() throws Exception {
        Client client = client();
        when(clientService.findAll()).thenReturn(List.of(client));
        when(clientService.findById(1L)).thenReturn(client);
        when(clientService.create(any(Client.class))).thenReturn(client);
        when(clientService.update(eq(1L), any(Client.class))).thenReturn(client);

        mockMvc.perform(get("/clients"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
        mockMvc.perform(get("/clients/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idClient").value(1));
        mockMvc.perform(post("/clients").contentType(MediaType.APPLICATION_JSON).content(clientJson()))
                .andExpect(status().isCreated());
        mockMvc.perform(put("/clients/1").contentType(MediaType.APPLICATION_JSON).content(clientJson()))
                .andExpect(status().isOk());
        mockMvc.perform(delete("/clients/1"))
                .andExpect(status().isNoContent());

        verify(clientService).deleteById(1L);
    }

    @Test
    void employe_findAll_findById_create_update_delete() throws Exception {
        Employe employe = employe();
        String json = """
                {"nom": "Ben Ali", "prenom": "Sami", "role": "AGENT"}
                """;
        when(employeService.findAll()).thenReturn(List.of(employe));
        when(employeService.findById(2L)).thenReturn(employe);
        when(employeService.create(any(Employe.class))).thenReturn(employe);
        when(employeService.update(eq(2L), any(Employe.class))).thenReturn(employe);

        mockMvc.perform(get("/employes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
        mockMvc.perform(get("/employes/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idEmploye").value(2));
        mockMvc.perform(post("/employes").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated());
        mockMvc.perform(put("/employes/2").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isOk());
        mockMvc.perform(delete("/employes/2"))
                .andExpect(status().isNoContent());

        verify(employeService).deleteById(2L);
    }

    @Test
    void equipement_findAll_findById_create_update_delete() throws Exception {
        Equipement equipement = equipement();
        String json = """
                {"libelle": "GPS"}
                """;
        when(equipementService.findAll()).thenReturn(List.of(equipement));
        when(equipementService.findById(3L)).thenReturn(equipement);
        when(equipementService.create(any(Equipement.class))).thenReturn(equipement);
        when(equipementService.update(eq(3L), any(Equipement.class))).thenReturn(equipement);

        mockMvc.perform(get("/equipements"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
        mockMvc.perform(get("/equipements/3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idEquipement").value(3));
        mockMvc.perform(post("/equipements").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated());
        mockMvc.perform(put("/equipements/3").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isOk());
        mockMvc.perform(delete("/equipements/3"))
                .andExpect(status().isNoContent());

        verify(equipementService).deleteById(3L);
    }

    @Test
    void maintenance_findAll_findById_create_update_delete() throws Exception {
        Maintenance maintenance = maintenance();
        String json = """
                {"dateDebut": "2026-01-10", "description": "Vidange"}
                """;
        when(maintenanceService.findAll()).thenReturn(List.of(maintenance));
        when(maintenanceService.findById(4L)).thenReturn(maintenance);
        when(maintenanceService.create(any(Maintenance.class))).thenReturn(maintenance);
        when(maintenanceService.update(eq(4L), any(Maintenance.class))).thenReturn(maintenance);

        mockMvc.perform(get("/maintenances"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
        mockMvc.perform(get("/maintenances/4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idMaintenance").value(4));
        mockMvc.perform(post("/maintenances").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated());
        mockMvc.perform(put("/maintenances/4").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isOk());
        mockMvc.perform(delete("/maintenances/4"))
                .andExpect(status().isNoContent());

        verify(maintenanceService).deleteById(4L);
    }

    @Test
    void paiement_findAll_findById() throws Exception {
        Paiement paiement = paiement();
        when(paiementService.findAll()).thenReturn(List.of(paiement));
        when(paiementService.findById(5L)).thenReturn(paiement);

        mockMvc.perform(get("/paiements"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
        mockMvc.perform(get("/paiements/5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idPaiement").value(5));
    }

    @Test
    void reservation_findAll_findById_create_update_delete() throws Exception {
        Reservation reservation = reservation();
        String json = """
                {"dateDebut": "2026-02-01", "dateFin": "2026-02-05", "statut": "CONFIRMEE"}
                """;
        when(reservationService.findAll()).thenReturn(List.of(reservation));
        when(reservationService.findById(6L)).thenReturn(reservation);
        when(reservationService.create(any(Reservation.class))).thenReturn(reservation);
        when(reservationService.update(eq(6L), any(Reservation.class))).thenReturn(reservation);

        mockMvc.perform(get("/reservations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
        mockMvc.perform(get("/reservations/6"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idReservation").value(6));
        mockMvc.perform(post("/reservations").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated());
        mockMvc.perform(put("/reservations/6").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isOk());
        mockMvc.perform(delete("/reservations/6"))
                .andExpect(status().isNoContent());

        verify(reservationService).deleteById(6L);
    }
}
