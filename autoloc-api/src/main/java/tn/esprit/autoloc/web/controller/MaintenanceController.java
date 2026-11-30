package tn.esprit.autoloc.web.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import tn.esprit.autoloc.service.IMaintenanceService;
import tn.esprit.autoloc.domain.Maintenance;
import tn.esprit.autoloc.web.dto.MaintenanceRequest;

@RestController
@RequestMapping("maintenances")
@RequiredArgsConstructor
@Tag(name = "Maintenances", description = "Gestion des maintenances")
public class MaintenanceController {

    private final IMaintenanceService maintenanceService;

    @GetMapping
    public List<Maintenance> findAll() { return maintenanceService.findAll(); }

    @GetMapping("{id}")
    public Maintenance findById(@PathVariable Long id) { return maintenanceService.findById(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Maintenance create(@RequestBody MaintenanceRequest request) {
        return maintenanceService.create(request.toEntity());
    }

    @PutMapping("{id}")
    public Maintenance update(@PathVariable Long id, @RequestBody MaintenanceRequest request) {
        return maintenanceService.update(id, request.toEntity());
    }

    @DeleteMapping("{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@PathVariable Long id) { maintenanceService.deleteById(id); }
}