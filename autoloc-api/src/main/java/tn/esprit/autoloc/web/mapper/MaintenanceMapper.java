package tn.esprit.autoloc.web.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import tn.esprit.autoloc.domain.Maintenance;
import tn.esprit.autoloc.web.dto.MaintenanceDto;

@Mapper(componentModel = "spring")
public interface MaintenanceMapper {

    @Mapping(target = "idVehicule", source = "vehicule.idVehicule")
    MaintenanceDto toDto(Maintenance maintenance);

    List<MaintenanceDto> toDtoList(List<Maintenance> maintenances);
}
