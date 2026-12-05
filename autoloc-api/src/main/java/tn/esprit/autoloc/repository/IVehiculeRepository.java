package tn.esprit.autoloc.repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import tn.esprit.autoloc.domain.Vehicule;

public interface IVehiculeRepository extends JpaRepository<Vehicule, Long> {

    List<Vehicule> findByTarifJournalierGreaterThanEqualOrderByTarifJournalierDesc(BigDecimal tarif);

    @Query("select v from Vehicule v where v.immatriculation = :immatriculation")
    Optional<Vehicule> findByImmatriculation(@Param("immatriculation") String immatriculation);

    @Query("""
            select v from Vehicule v
            where v.agence.effectif >= :effectif
            order by v.immatriculation
            """)
    List<Vehicule> findByEffectifAgenceGreaterThanEqual(@Param("effectif") Integer effectif);

    @Query("select distinct v.marque from Vehicule v order by v.marque")
    List<String> findMarquesDistinctes();

    @Query("""
            select v from Vehicule v
            where v.tarifJournalier > (select avg(v2.tarifJournalier) from Vehicule v2)
            order by v.tarifJournalier desc
            """)
    List<Vehicule> findByTarifJournalierSuperieurMoyenne();
}
