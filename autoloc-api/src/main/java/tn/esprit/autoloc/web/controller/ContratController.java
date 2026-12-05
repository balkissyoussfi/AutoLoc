package tn.esprit.autoloc.web.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import tn.esprit.autoloc.service.IContratService;
import tn.esprit.autoloc.web.dto.ContratDto;
import tn.esprit.autoloc.web.dto.ContratRequest;
import tn.esprit.autoloc.web.mapper.ContratMapper;

@RestController
@RequestMapping("contrats")
@RequiredArgsConstructor
@Tag(name = "Contrats", description = "Gestion des contrats de location")
public class ContratController {

    private final IContratService contratService;
    private final ContratMapper contratMapper;

    @GetMapping
    public List<ContratDto> findAll() {
        return contratMapper.toDtoList(contratService.findAll());
    }

    @GetMapping("annee-courante")
    public List<ContratDto> findAnneeCourante() {
        return contratMapper.toDtoList(contratService.findContratsAnneeCourante());
    }

    @GetMapping("{id}")
    public ContratDto findById(@PathVariable Long id) {
        return contratMapper.toDto(contratService.findById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ContratDto create(@Valid @RequestBody ContratRequest request) {
        return contratMapper.toDto(contratService.create(request.toEntity()));
    }

    @PutMapping("{id}")
    public ContratDto update(@PathVariable Long id, @Valid @RequestBody ContratRequest request) {
        return contratMapper.toDto(contratService.update(id, request.toEntity()));
    }

    @DeleteMapping("{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@PathVariable Long id) {
        contratService.deleteById(id);
    }
}
