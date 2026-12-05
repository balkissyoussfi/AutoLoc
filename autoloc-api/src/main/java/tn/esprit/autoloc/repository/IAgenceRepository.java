package tn.esprit.autoloc.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import tn.esprit.autoloc.domain.Agence;

public interface IAgenceRepository extends JpaRepository<Agence, Long> {

    Optional<Agence> findByNom(String nom);

    List<Agence> findByAdresseContainingIgnoreCase(String fragment);

    @Query("""
            select new tn.esprit.autoloc.repository.AgenceVehiculeCount(a.idAgence, a.nom, count(v))
            from Agence a
            left join a.vehicules v
            group by a.idAgence, a.nom
            order by a.nom
            """)
    List<AgenceVehiculeCount> findAgencesAvecNombreVehicules();
}
