package tn.esprit.autoloc.web.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.web.dto.ReservationDto;

@Mapper(componentModel = "spring")
public interface ReservationMapper {

    @Mapping(target = "idVehicule", source = "vehicule.idVehicule")
    @Mapping(target = "idClient", source = "client.idClient")
    @Mapping(target = "idContrat", source = "contrat.idContrat")
    ReservationDto toDto(Reservation reservation);

    List<ReservationDto> toDtoList(List<Reservation> reservations);
}
