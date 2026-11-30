package tn.esprit.autoloc.web.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import tn.esprit.autoloc.service.IReservationService;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.web.dto.ReservationRequest;

@RestController
@RequestMapping("reservations")
@RequiredArgsConstructor
@Tag(name = "Reservations", description = "Gestion des réservations")
public class ReservationController {

    private final IReservationService reservationService;

    @GetMapping
    public List<Reservation> findAll() { return reservationService.findAll(); }

    @GetMapping("{id}")
    public Reservation findById(@PathVariable Long id) { return reservationService.findById(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Reservation create(@RequestBody ReservationRequest request) {
        return reservationService.create(request.toEntity());
    }

    @PutMapping("{id}")
    public Reservation update(@PathVariable Long id, @RequestBody ReservationRequest request) {
        return reservationService.update(id, request.toEntity());
    }

    @DeleteMapping("{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@PathVariable Long id) { reservationService.deleteById(id); }
}