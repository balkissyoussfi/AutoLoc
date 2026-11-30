package tn.esprit.autoloc.web.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.service.IContratService;
import tn.esprit.autoloc.web.dto.ContratRequest;

@RestController
@RequestMapping("contrats")
@RequiredArgsConstructor
@Tag(name = "Contrats", description = "Gestion des contrats de location")
public class ContratController {

    private final IContratService contratService;

    @GetMapping
    public List<Contrat> findAll() { return contratService.findAll(); }

    @GetMapping("{id}")
    public Contrat findById(@PathVariable Long id) { return contratService.findById(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Contrat create(@RequestBody ContratRequest request) {
        return contratService.create(request.toEntity());
    }

    @PutMapping("{id}")
    public Contrat update(@PathVariable Long id, @RequestBody ContratRequest request) {
        return contratService.update(id, request.toEntity());
    }

    @DeleteMapping("{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@PathVariable Long id) { contratService.deleteById(id); }
}