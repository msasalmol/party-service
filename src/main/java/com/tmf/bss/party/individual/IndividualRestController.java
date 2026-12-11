package com.tmf.bss.party.individual;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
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

    @GetMapping("/individual")
    public ResponseEntity<List<IndividualResponse>> listIndividual(@Min(0)
                                                                   @RequestParam(name = "offset", defaultValue = "0") int offset,
                                                                   @Min(1)
                                                                   @Max(100)
                                                                   @RequestParam(name = "limit", defaultValue = "20") int limit) {
        Page<Individual> result = service.getOffsetBaseResult(offset, limit);
        String href = ServletUriComponentsBuilder.fromCurrentRequestUri().toUriString();

        List<IndividualResponse> responses = result.getContent().stream()
                .map(ind -> IndividualResponse.from(ind, href + "/" + ind.getId()))
                .toList();

        return ResponseEntity.status(HttpStatus.OK)
                .header("X-Total-Count", String.valueOf(result.getTotalElements()))
                .header("X-Result-Count", String.valueOf(result.getNumberOfElements()))
                .body(responses);
    }
}
