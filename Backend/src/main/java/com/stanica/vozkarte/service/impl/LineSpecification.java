package com.stanica.vozkarte.service.impl;

import com.stanica.vozkarte.dto.FilterDTO;
import com.stanica.vozkarte.entity.Line;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.data.jpa.domain.Specification;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class LineSpecification {

    public static Specification<Line> filterByCriteria(FilterDTO filterDTO) {
        return new Specification<Line>() {
            @Override
            public Predicate toPredicate(Root<Line> root, CriteriaQuery<?> query, CriteriaBuilder criteriaBuilder) {
                Predicate predicate = criteriaBuilder.conjunction(); // Prazan predicate koji ćemo kasnije nadograditi

                // Datum putovanja je obavezan, poredi samo datum (ne vreme)
                if (filterDTO.getTravelDate() != null) {
                    LocalDate travelDate = filterDTO.getTravelDate();
                    // Pronalazimo samo linije čiji je datum polaska isti kao filterDate
                    Predicate datePredicate = criteriaBuilder.equal(
                            criteriaBuilder.function("DATE", LocalDate.class, root.get("departureTime")),
                            travelDate
                    );
                    predicate = criteriaBuilder.and(predicate, datePredicate);
                }

                // Stanica OD je opcionalna
                if (filterDTO.getStartStationId() != null) {
                    predicate = criteriaBuilder.and(predicate,
                            criteriaBuilder.equal(root.get("startStation").get("id"), filterDTO.getStartStationId()));
                }

                // Stanica DO je opcionalna
                if (filterDTO.getEndStationId() != null) {
                    predicate = criteriaBuilder.and(predicate,
                            criteriaBuilder.equal(root.get("endStation").get("id"), filterDTO.getEndStationId()));
                }

                // departureTime je u budućnosti
                predicate = criteriaBuilder.and(predicate, criteriaBuilder.greaterThanOrEqualTo(
                        root.get("departureTime"),
                        LocalDateTime.now()
                ));

                return predicate; // Vraćamo konačni predicate
            }
        };
    }
}