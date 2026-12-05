package tn.esprit.autoloc.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.Utils;
import tn.esprit.autoloc.calcul.IOffreStrategy;
import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.IEquipementRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;

@Service
public class VehiculeServiceImpl extends GenericServiceImpl<Vehicule, Long> implements IVehiculeService {

    private static final BigDecimal TARIF_DEFAUT = new BigDecimal("50.00");

    private final IVehiculeRepository vehiculeRepository;
    private final Map<String, IOffreStrategy> offres;
    private final IAgenceRepository agenceRepo;
    private final IEquipementRepository equipementRepo;

    public VehiculeServiceImpl(IVehiculeRepository vehiculeRepository, Map<String, IOffreStrategy> offres,
                               IAgenceRepository agenceRepo, IEquipementRepository equipementRepo) {
        super(vehiculeRepository);
        this.vehiculeRepository = vehiculeRepository;
        this.offres = offres;
        this.agenceRepo = agenceRepo;
        this.equipementRepo = equipementRepo;
    }

    @Override
    protected String getEntityName() {
        return "Vehicule";
    }

    @Override
    protected Long getId(Vehicule vehicule) {
        return vehicule.getIdVehicule();
    }

    @Override
    protected void setFields(Vehicule source, Vehicule target) {
        target.setImmatriculation(source.getImmatriculation());
        target.setMarque(source.getMarque());
        target.setModele(source.getModele());
        target.setCategorie(source.getCategorie());
        target.setTarifJournalier(source.getTarifJournalier());
        target.setStatut(source.getStatut());
        target.setAgence(source.getAgence());
    }

    @Override
    public boolean check(Vehicule vehicule, boolean isNew) {
        if (vehicule == null) {
            return false;
        }
        return Utils.isNotEmpty(vehicule.getImmatriculation())
                && Utils.isNotEmpty(vehicule.getMarque())
                && Utils.isNotEmpty(vehicule.getModele())
                && vehicule.getCategorie() != null
                && vehicule.getTarifJournalier() != null
                && vehicule.getStatut() != null;
    }

    @Override
    public double calculTarif(Vehicule vehicule, int nbJours, VehiculeOffre offre) {
        return offres.get(offre.getBeanName())
                .calculer(vehicule.getTarifJournalier().doubleValue(), nbJours);
    }

    @Override @Transactional
    public void desaffecter(Long id) { findById(id).setAgence(null); }

    @Override @Transactional
    public void affecterAgence(Long idV, Long idA) {
        findById(idV).setAgence(agenceRepo.findById(idA).orElseThrow());
    }

    @Override @Transactional
    public void affecterEquipement(Long idV, Long idE) {
        findById(idV).getEquipements().add(equipementRepo.findById(idE).orElseThrow());
    }

    @Override
    public List<Vehicule> findByTarifJournalierMinimum(BigDecimal tarif) {
        return vehiculeRepository.findByTarifJournalierGreaterThanEqualOrderByTarifJournalierDesc(tarif);
    }

    @Override
    public Vehicule findByImmatriculation(String immatriculation) {
        return vehiculeRepository.findByImmatriculation(immatriculation)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicule", "l'immatriculation", immatriculation));
    }

    @Override
    public List<Vehicule> findByEffectifAgenceMinimum(Integer effectif) {
        return vehiculeRepository.findByEffectifAgenceGreaterThanEqual(effectif);
    }

    @Override
    public List<String> findMarques() {
        return vehiculeRepository.findMarquesDistinctes();
    }

    @Override
    public List<Vehicule> findVehiculesTarifSuperieurMoyenne() {
        return vehiculeRepository.findByTarifJournalierSuperieurMoyenne();
    }

    @Override
    @Transactional
    public Vehicule ajouterVehiculeParDefaut() {
        String dateDuJour = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        String suffixe = UUID.randomUUID().toString().substring(0, 4).toUpperCase();

        Vehicule vehicule = new Vehicule();
        vehicule.setImmatriculation("DEF-" + dateDuJour + "-" + suffixe);
        vehicule.setMarque("Renault");
        vehicule.setModele("Clio");
        vehicule.setCategorie(CategorieVehicule.CITADINE);
        vehicule.setTarifJournalier(TARIF_DEFAUT);
        vehicule.setStatut(StatutVehicule.DISPONIBLE);
        return create(vehicule);
    }
}
