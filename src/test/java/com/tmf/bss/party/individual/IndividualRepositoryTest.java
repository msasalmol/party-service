package com.tmf.bss.party.individual;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;


@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class IndividualRepositoryTest {
    @Autowired
    IndividualRepository repository;

    @Autowired
    TestEntityManager entityManager;

    @Test
    public void saveAndLoad_persistsAllFieldsWithInitialState() {
        Individual individual = Individual.create("Mayur", "Asalmol", LocalDate.of(1990, 1, 15));
        Individual saved = repository.saveAndFlush(individual);
        entityManager.clear();
        Individual loaded = repository.findById(saved.getId()).orElseThrow();
        Assertions.assertNotNull(loaded);

        assertThat(loaded.getId()).isEqualTo(saved.getId());
        assertThat(loaded.getGivenName()).isEqualTo(saved.getGivenName());
        assertThat(loaded.getFamilyName()).isEqualTo(saved.getFamilyName());
        assertThat(loaded.getBirthDate()).isEqualTo(saved.getBirthDate());
        assertThat(loaded.getCreatedAt()).isEqualTo(saved.getCreatedAt());
        assertThat(loaded.getUpdatedAt()).isEqualTo(saved.getUpdatedAt());
        assertThat(loaded.getVersion()).isEqualTo(saved.getVersion());
        assertThat(loaded.getStatus()).isEqualTo(saved.getStatus());

    }
}