package tn.esprit.autoloc.web.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import tn.esprit.autoloc.service.IEquipementService;
import tn.esprit.autoloc.web.dto.EquipementDto;
import tn.esprit.autoloc.web.dto.EquipementRequest;
import tn.esprit.autoloc.web.mapper.EquipementMapper;

@RestController
@RequestMapping("equipements")
@RequiredArgsConstructor
@Tag(name = "Equipements", description = "Gestion des équipements")
public class EquipementController {

    private final IEquipementService equipementService;
    private final EquipementMapper equipementMapper;

    @GetMapping
    public List<EquipementDto> findAll() {
        return equipementMapper.toDtoList(equipementService.findAll());
    }

    @GetMapping("{id}")
    public EquipementDto findById(@PathVariable Long id) {
        return equipementMapper.toDto(equipementService.findById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EquipementDto create(@Valid @RequestBody EquipementRequest request) {
        return equipementMapper.toDto(equipementService.create(request.toEntity()));
    }

    @PutMapping("{id}")
    public EquipementDto update(@PathVariable Long id, @Valid @RequestBody EquipementRequest request) {
        return equipementMapper.toDto(equipementService.update(id, request.toEntity()));
    }

    @DeleteMapping("{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@PathVariable Long id) {
        equipementService.deleteById(id);
    }
}
