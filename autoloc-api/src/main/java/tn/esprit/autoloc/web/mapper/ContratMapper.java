package tn.esprit.autoloc.web.mapper;

import java.util.List;

import org.mapstruct.Mapper;

import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.web.dto.ContratDto;

@Mapper(componentModel = "spring")
public interface ContratMapper {

    ContratDto toDto(Contrat contrat);

    List<ContratDto> toDtoList(List<Contrat> contrats);
}
