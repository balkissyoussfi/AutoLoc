package tn.esprit.autoloc.web.mapper;

import java.util.List;

import org.mapstruct.Mapper;

import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.web.dto.EquipementDto;

@Mapper(componentModel = "spring")
public interface EquipementMapper {

    EquipementDto toDto(Equipement equipement);

    List<EquipementDto> toDtoList(List<Equipement> equipements);
}
