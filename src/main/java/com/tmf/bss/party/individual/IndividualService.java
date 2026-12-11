package com.tmf.bss.party.individual;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class IndividualService {

    private final IndividualRepository repository;

    public IndividualService(IndividualRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = false)
    public Individual create(CreateIndividualRequest request) {
        Individual individual = Individual.create(
                request.givenName(),
                request.familyName(),
                request.birthDate());
        return repository.save(individual);
    }

    public Individual get(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new IndividualNotFoundException("Individual not found for id: " + id));
    }


    public Page<Individual> getOffsetBaseResult(int offset, int limit) {
        OffsetBasePageRequest request = new OffsetBasePageRequest(offset,limit, Sort.by("createdAt", "id"));
        return repository.findAll(request);
    }

}
