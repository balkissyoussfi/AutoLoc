package tn.esprit.autoloc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.service.IAgenceService;

@Disabled("Ancien test d'atelier (intégration MySQL) — désactivé au profit des tests unitaires des services")
@SpringBootTest
public class AgenceTests {

    @Autowired
    private IAgenceService agenceService;

    @Autowired
    private AgenceRepositoryMock basicAgenceRepository;

    @Autowired
    private IAgenceRepository fullAgenceRepository;


    @Test
    void basicAddAgence() {
        addAgence(basicAgenceRepository);
    }

    @Test
    void fullAddAgence() {
        addAgence(fullAgenceRepository);
    }

    private void addAgence(CrudRepository<Agence, Long> repository) {
        int suffixe = Math.abs((int) System.currentTimeMillis());

        Agence agence = new Agence();
        agence.setNom("Agence ariana");
        agence.setAdresse("1 Rue Hedi");
        agence.setTelephone("71585874");
        agence.setVille("Tunis");

        Vehicule v1 = new Vehicule();
        v1.setCategorie(CategorieVehicule.SUV);
        v1.setImmatriculation("785414TU96" + suffixe);
        v1.setMarque("Isuzu");
        v1.setModele("DMax");
        v1.setStatut(StatutVehicule.MAINTENANCE);
        v1.setTarifJournalier(new BigDecimal("100"));
        v1.setAgence(agence);

        Vehicule v2 = new Vehicule();
        v2.setCategorie(CategorieVehicule.UTILITAIRE);
        v2.setImmatriculation("785414TU95" + suffixe);
        v2.setMarque("Toyota");
        v2.setModele("Yaris");
        v2.setStatut(StatutVehicule.DISPONIBLE);
        v2.setTarifJournalier(new BigDecimal("80"));
        v2.setAgence(agence);

        Set<Vehicule> vehicules = new HashSet<>();
        vehicules.add(v1);
        vehicules.add(v2);
        agence.setVehicules(vehicules);

        Agence saved = repository.save(agence);

        assertNotNull(saved.getIdAgence());
        assertEquals(2, saved.getVehicules().size());
    }


    @Test
    void basicLoadAgence() {
        loadAgence(basicAgenceRepository, "Basic (CrudRepository)");
    }

    @Test
    void fullLoadAgence() {
        loadAgence(fullAgenceRepository, "Full (JpaRepository)");
    }

    private void loadAgence(CrudRepository<Agence, Long> repository, String typeDepot) {
        StringBuilder sb = new StringBuilder();
        sb.append("\nType de dépôt : ").append(typeDepot);
        for (Agence a : repository.findAll()) {
            assertNotNull(a.getIdAgence());
            sb.append("\n").append(a.getIdAgence()).append(" | ").append(a.getNom())
                    .append("\nVehicules Count : ").append(a.getVehicules().size());
            for (Vehicule v : a.getVehicules())
                sb.append("\n=== ").append(v.getIdVehicule()).append("|").append(v.getImmatriculation());
        }
        System.out.println(sb);
    }

    @Test
    void loadSortedAgences() {
        Sort sort = Sort.by(Sort.Direction.DESC, "idAgence");
        List<Agence> agences = fullAgenceRepository.findAll(sort);

        StringBuilder sb = new StringBuilder();
        sb.append("\nAgences triées par id décroissant :");
        for (Agence a : agences) {
            sb.append("\n").append(a.getIdAgence()).append(" | ").append(a.getNom())
                    .append(" | ").append(a.getVille()).append(" | ").append(a.getAdresse());
        }
        System.out.println(sb);

        for (int i = 1; i < agences.size(); i++) {
            assertTrue(agences.get(i - 1).getIdAgence() > agences.get(i).getIdAgence());
        }
    }

    @Test
    void loadPagedAgences() {
        Sort sort = Sort.by(Sort.Direction.DESC, "idAgence");
        Pageable pageable = PageRequest.of(0, 2, sort);
        Page<Agence> page = fullAgenceRepository.findAll(pageable);

        StringBuilder sb = new StringBuilder();
        sb.append("\nNombre total de pages : ").append(page.getTotalPages());

        while (true) {
            assertTrue(page.getContent().size() <= 2);

            sb.append("\n\nPage en cours : ").append(page.getNumber() + 1)
                    .append(" / ").append(page.getTotalPages());
            sb.append("\nAgences de cette page :");
            for (Agence a : page.getContent()) {
                sb.append("\n").append(a.getIdAgence()).append(" | ").append(a.getNom())
                        .append(" | ").append(a.getVille()).append(" | ").append(a.getAdresse());
            }

            if (!page.hasNext()) {
                break;
            }
            pageable = page.nextPageable();
            page = fullAgenceRepository.findAll(pageable);
        }

        System.out.println(sb);
    }

    @Test
    void createAgence() {
        Agence a = new Agence();
        a.setNom("Agence Centre");
        a.setVille("Tunis");
        a.setAdresse("Avenue Habib Bourguiba");
        a.setTelephone("71000000");

        Agence saved = agenceService.create(a);

        assertNotNull(saved.getIdAgence());
        System.out.println("Agence créée avec l'id : " + saved.getIdAgence());
    }
}

@Repository
interface AgenceRepositoryMock extends CrudRepository<Agence, Long> {
}