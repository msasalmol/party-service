package com.tmf.bss.party.individual;

import com.tmf.bss.party.outbox.OutboxEvent;
import com.tmf.bss.party.outbox.OutboxEventRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class IndividualService {

    private final IndividualRepository repository;

    private final OutboxEventRepository eventRepository;

    private final JsonMapper mapper;

    public IndividualService(IndividualRepository repository,
                             OutboxEventRepository eventRepository,
                             JsonMapper mapper) {
        this.repository = repository;
        this.eventRepository = eventRepository;
        this.mapper = mapper;
    }

    @Transactional(readOnly = false)
    public Individual create(CreateIndividualRequest request) {
        Individual individual = Individual.create(
                request.givenName(),
                request.familyName(),
                request.birthDate());

        Individual saved = repository.save(individual);
        IndividualCreateEvent event = IndividualCreateEvent.from(saved);

        String payload = mapper.writeValueAsString(event);

        OutboxEvent pending = OutboxEvent.pending(
                "Individual",
                saved.getId(),
                "IndividualCreateEvent",
                payload
        );

        eventRepository.save(pending);

        return saved;
    }

    public Individual get(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new IndividualNotFoundException("Individual not found for id: " + id));
    }


    public Page<Individual> getOffsetBaseResult(int offset, int limit) {
        OffsetBasePageRequest request = new OffsetBasePageRequest(offset, limit, Sort.by("createdAt", "id"));
        return repository.findAll(request);
    }

}
