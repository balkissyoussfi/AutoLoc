package tn.esprit.autoloc.web.controller;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import tn.esprit.autoloc.service.IVehiculeService;
import tn.esprit.autoloc.web.dto.VehiculeDto;
import tn.esprit.autoloc.web.dto.VehiculeRequest;
import tn.esprit.autoloc.web.mapper.VehiculeMapper;

@RestController
@RequestMapping("vehicules")
@RequiredArgsConstructor
@Tag(name = "Vehicules", description = "Gestion des véhicules")
public class VehiculeController {

    private final IVehiculeService vehiculeService;
    private final VehiculeMapper vehiculeMapper;

    @GetMapping
    public List<VehiculeDto> findAll() {
        return vehiculeMapper.toDtoList(vehiculeService.findAll());
    }

    @GetMapping("marques")
    public List<String> findMarques() {
        return vehiculeService.findMarques();
    }

    @GetMapping("recherche/immatriculation/{immatriculation}")
    public VehiculeDto findByImmatriculation(@PathVariable String immatriculation) {
        return vehiculeMapper.toDto(vehiculeService.findByImmatriculation(immatriculation));
    }

    @GetMapping("recherche/tarif-minimum/{tarif}")
    public List<VehiculeDto> findByTarifMinimum(@PathVariable BigDecimal tarif) {
        return vehiculeMapper.toDtoList(vehiculeService.findByTarifJournalierMinimum(tarif));
    }

    @GetMapping("recherche/effectif-agence/{effectif}")
    public List<VehiculeDto> findByEffectifAgence(@PathVariable Integer effectif) {
        return vehiculeMapper.toDtoList(vehiculeService.findByEffectifAgenceMinimum(effectif));
    }

    @GetMapping("recherche/tarif-superieur-moyenne")
    public List<VehiculeDto> findTarifSuperieurMoyenne() {
        return vehiculeMapper.toDtoList(vehiculeService.findVehiculesTarifSuperieurMoyenne());
    }

    @PostMapping("defaut")
    @ResponseStatus(HttpStatus.CREATED)
    public VehiculeDto ajouterVehiculeParDefaut() {
        return vehiculeMapper.toDto(vehiculeService.ajouterVehiculeParDefaut());
    }

    @GetMapping("{id}")
    public VehiculeDto findById(@PathVariable Long id) {
        return vehiculeMapper.toDto(vehiculeService.findById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VehiculeDto create(@Valid @RequestBody VehiculeRequest request) {
        return vehiculeMapper.toDto(vehiculeService.create(request.toEntity()));
    }

    @PutMapping("{id}")
    public VehiculeDto update(@PathVariable Long id, @Valid @RequestBody VehiculeRequest request) {
        return vehiculeMapper.toDto(vehiculeService.update(id, request.toEntity()));
    }

    @DeleteMapping("{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@PathVariable Long id) {
        vehiculeService.deleteById(id);
    }

    @PutMapping("{id}/desaffecter")
    public void desaffecter(@PathVariable Long id) {
        vehiculeService.desaffecter(id);
    }

    @PutMapping("{idV}/agences/{idA}")
    public void affecterAgence(@PathVariable Long idV, @PathVariable Long idA) {
        vehiculeService.affecterAgence(idV, idA);
    }

    @PutMapping("{idV}/equipements/{idE}")
    public void affecterEquipement(@PathVariable Long idV, @PathVariable Long idE) {
        vehiculeService.affecterEquipement(idV, idE);
    }
}
