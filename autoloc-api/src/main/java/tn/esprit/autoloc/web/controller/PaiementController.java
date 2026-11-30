package tn.esprit.autoloc.web.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import tn.esprit.autoloc.service.IPaiementService;
import tn.esprit.autoloc.web.dto.PaiementDto;
import tn.esprit.autoloc.web.mapper.PaiementMapper;

@RestController
@RequestMapping("paiements")
@RequiredArgsConstructor
@Tag(name = "Paiements", description = "Consultation des paiements")
public class PaiementController {

    private final IPaiementService paiementService;
    private final PaiementMapper paiementMapper;

    @GetMapping
    public List<PaiementDto> findAll() {
        return paiementMapper.toDtoList(paiementService.findAll());
    }

    @GetMapping("{id}")
    public PaiementDto findById(@PathVariable Long id) {
        return paiementMapper.toDto(paiementService.findById(id));
    }
}
