package com.tmf.bss.party.individual;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface IndividualRepository extends JpaRepository<Individual, UUID> {
}
