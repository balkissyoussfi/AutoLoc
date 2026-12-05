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
        LocalDate aujourdHui = LocalDate.now();
        LocalDate debut = LocalDate.of(aujourdHui.getYear(), 1, 1);
        LocalDate fin = LocalDate.of(aujourdHui.getYear(), 12, 31);
        return contratRepository.findByDateSignatureBetween(debut, fin);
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
