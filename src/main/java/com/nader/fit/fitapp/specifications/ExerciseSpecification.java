package com.nader.fit.fitapp.specifications;

import com.nader.fit.fitapp.domain.Exercise;
import org.springframework.data.jpa.domain.Specification;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;

public class ExerciseSpecification {

    public static Specification<Exercise> filterBy(
            List<String> muscleGroups,
            String equipment,
            List<String> difficulty,
            String category) {

        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            // Always filter for non-deleted exercises
            predicates.add(criteriaBuilder.isNull(root.get("deletedAt")));

            if (muscleGroups != null && !muscleGroups.isEmpty()) {
                // This assumes muscleGroups is a List<String> in your Exercise entity
                // If it's a JSONB or text field, the query logic will be different
                predicates.add(root.get("muscleGroups").in(muscleGroups));
            }

            if (equipment != null && !equipment.isBlank()) {
                predicates.add(criteriaBuilder.equal(criteriaBuilder.lower(root.get("equipment")), equipment.toLowerCase()));
            }

            if (difficulty != null && !difficulty.isEmpty()) {
                predicates.add(root.get("difficulty").in(difficulty));
            }

            if (category != null && !category.isBlank()) {
                predicates.add(criteriaBuilder.equal(criteriaBuilder.lower(root.get("category")), category.toLowerCase()));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}