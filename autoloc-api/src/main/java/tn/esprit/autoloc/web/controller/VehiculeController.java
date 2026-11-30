package tn.esprit.autoloc.web.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.service.IVehiculeService;
import tn.esprit.autoloc.web.dto.VehiculeRequest;

@RestController
@RequestMapping("vehicules")
@RequiredArgsConstructor
@Tag(name = "Vehicules", description = "Gestion des véhicules")
public class VehiculeController {

    private final IVehiculeService vehiculeService;

    @GetMapping
    public List<Vehicule> findAll() { return vehiculeService.findAll(); }

    @GetMapping("{id}")
    public Vehicule findById(@PathVariable Long id) { return vehiculeService.findById(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Vehicule create(@RequestBody VehiculeRequest request) {
        return vehiculeService.create(request.toEntity());
    }

    @PutMapping("{id}")
    public Vehicule update(@PathVariable Long id, @RequestBody VehiculeRequest request) {
        return vehiculeService.update(id, request.toEntity());
    }

    @DeleteMapping("{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@PathVariable Long id) { vehiculeService.deleteById(id); }

    @PutMapping("{id}/desaffecter")
    public void desaffecter(@PathVariable Long id) { vehiculeService.desaffecter(id); }

    @PutMapping("{idV}/agences/{idA}")
    public void affecterAgence(@PathVariable Long idV, @PathVariable Long idA) { vehiculeService.affecterAgence(idV, idA); }

    @PutMapping("{idV}/equipements/{idE}")
    public void affecterEquipement(@PathVariable Long idV, @PathVariable Long idE) { vehiculeService.affecterEquipement(idV, idE); }
}