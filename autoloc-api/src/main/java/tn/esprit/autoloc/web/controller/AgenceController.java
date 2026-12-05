package tn.esprit.autoloc.web.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import tn.esprit.autoloc.repository.AgenceVehiculeCount;
import tn.esprit.autoloc.service.IAgenceService;
import tn.esprit.autoloc.web.dto.AgenceDto;
import tn.esprit.autoloc.web.dto.AgenceRequest;
import tn.esprit.autoloc.web.mapper.AgenceMapper;

@RestController
@RequestMapping("agences")
@RequiredArgsConstructor
@Tag(name = "Agences", description = "Gestion des agences de location")
public class AgenceController {

    private final IAgenceService agenceService;
    private final AgenceMapper agenceMapper;

    @Operation(summary = "Lister les agences")
    @GetMapping
    public List<AgenceDto> findAll() {
        return agenceMapper.toDtoList(agenceService.findAll());
    }

    @Operation(summary = "Rechercher une agence par nom exact")
    @ApiResponse(responseCode = "200", description = "Agence trouvée")
    @ApiResponse(responseCode = "404", description = "Agence introuvable")
    @ApiResponse(responseCode = "409", description = "Plusieurs agences portent ce nom")
    @GetMapping("recherche/nom/{nom}")
    public AgenceDto findByNom(@PathVariable String nom) {
        return agenceMapper.toDto(agenceService.findByNom(nom));
    }

    @Operation(summary = "Rechercher les agences dont l'adresse contient un fragment")
    @GetMapping("recherche/adresse")
    public List<AgenceDto> findByAdresse(@RequestParam String fragment) {
        return agenceMapper.toDtoList(agenceService.findByAdresseContaining(fragment));
    }

    @Operation(summary = "Lister les agences avec leur nombre de véhicules")
    @GetMapping("avec-vehicules")
    public List<AgenceVehiculeCount> findAvecNombreVehicules() {
        return agenceService.findAgencesAvecNombreVehicules();
    }

    @Operation(summary = "Consulter une agence")
    @ApiResponse(responseCode = "200", description = "Succès")
    @ApiResponse(responseCode = "404", description = "Non trouvé")
    @GetMapping("{id}")
    public AgenceDto findById(@Parameter(description = "Identifiant") @PathVariable Long id) {
        return agenceMapper.toDto(agenceService.findById(id));
    }

    @Operation(summary = "Ajouter une agence")
    @ApiResponse(responseCode = "201", description = "Agence créée")
    @ApiResponse(responseCode = "400", description = "Données invalides")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AgenceDto create(@Valid @RequestBody AgenceRequest request) {
        return agenceMapper.toDto(agenceService.create(request.toEntity()));
    }

    @Operation(summary = "Modifier une agence")
    @ApiResponse(responseCode = "200", description = "Agence modifiée")
    @ApiResponse(responseCode = "404", description = "Agence introuvable")
    @ApiResponse(responseCode = "400", description = "Données invalides")
    @PutMapping("{id}")
    public AgenceDto update(@Parameter(description = "Identifiant") @PathVariable Long id,
                            @Valid @RequestBody AgenceRequest request) {
        return agenceMapper.toDto(agenceService.update(id, request.toEntity()));
    }

    @Operation(summary = "Supprimer une agence")
    @ApiResponse(responseCode = "204", description = "Agence supprimée")
    @ApiResponse(responseCode = "404", description = "Agence introuvable")
    @DeleteMapping("{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@Parameter(description = "Identifiant") @PathVariable Long id) {
        agenceService.deleteById(id);
    }

    @Operation(summary = "Modifier une agence en ajoutant une liste de nouveaux employés")
    @PutMapping("{id}/employes")
    public AgenceDto updateAvecEmployes(@PathVariable Long id,
                                        @Valid @RequestBody AgenceRequest request) {
        return agenceMapper.toDto(agenceService.updateAvecEmployes(id, request.toEntity()));
    }
}
