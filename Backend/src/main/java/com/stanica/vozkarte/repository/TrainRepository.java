package com.stanica.vozkarte.repository;

import com.stanica.vozkarte.entity.Train;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TrainRepository extends JpaRepository<Train, Long> {
    // Spring Data JPA automatski obezbeđuje osnovne CRUD operacije
    boolean existsByName(String name);
}