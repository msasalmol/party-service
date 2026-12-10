package com.tmf.bss.party.individual;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/tmf-api/partyManagement/v4")
public class IndividualRestController {

    private final IndividualService service;

    public IndividualRestController(IndividualService service) {
        this.service = service;
    }

    @PostMapping("/individual")
    public ResponseEntity<IndividualResponse> createIndividual(@Valid @RequestBody CreateIndividualRequest request) {
        Individual saved = service.create(request);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(saved.getId())
                .toUri();

        IndividualResponse response = IndividualResponse.from(saved, location.toString());
        return ResponseEntity.created(location).body(response);
    }

    @GetMapping("/individual/{id}")
    public ResponseEntity<IndividualResponse> getIndividual(@PathVariable UUID id) {
        Individual loaded = service.get(id);

        String href = ServletUriComponentsBuilder.fromCurrentRequest().toUriString();

        IndividualResponse response = IndividualResponse.from(loaded, href);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
}
