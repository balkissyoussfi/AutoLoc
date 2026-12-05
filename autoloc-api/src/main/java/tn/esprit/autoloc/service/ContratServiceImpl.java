package tn.esprit.autoloc.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.repository.IContratRepository;

@Service
public class ContratServiceImpl extends GenericServiceImpl<Contrat, Long> implements IContratService {

    private final IContratRepository contratRepository;

    public ContratServiceImpl(IContratRepository repository) {
        super(repository);
        this.contratRepository = repository;
    }

    @Override
    public boolean check(Contrat e, boolean isNew) {
        return e.getDateSignature() != null && e.getMontantTotal() != null;
    }

    @Override
    public List<Contrat> findContratsAnneeCourante() {
        int annee = LocalDate.now().getYear();
        return contratRepository.findByDateSignatureBetween(
                LocalDate.of(annee, 1, 1),
                LocalDate.of(annee, 12, 31));
    }

    @Override protected String getEntityName() { return "Contrat"; }
    @Override protected Long getId(Contrat e) { return e.getIdContrat(); }

    @Override
    protected void setFields(Contrat source, Contrat target) {
        target.setDateSignature(source.getDateSignature());
        target.setMontantTotal(source.getMontantTotal());
        target.setValide(source.isValide());
    }
}
