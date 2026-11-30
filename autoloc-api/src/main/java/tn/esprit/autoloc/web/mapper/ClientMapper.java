package tn.esprit.autoloc.web.mapper;

import java.util.List;

import org.mapstruct.Mapper;

import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.web.dto.ClientDto;

@Mapper(componentModel = "spring")
public interface ClientMapper {

    ClientDto toDto(Client client);

    List<ClientDto> toDtoList(List<Client> clients);
}
