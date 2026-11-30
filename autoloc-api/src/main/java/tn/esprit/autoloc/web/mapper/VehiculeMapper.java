package tn.esprit.autoloc.web.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.web.dto.VehiculeDto;

@Mapper(componentModel = "spring")
public interface VehiculeMapper {

    @Mapping(target = "idAgence", source = "agence.idAgence")
    VehiculeDto toDto(Vehicule vehicule);

    List<VehiculeDto> toDtoList(List<Vehicule> vehicules);
}
