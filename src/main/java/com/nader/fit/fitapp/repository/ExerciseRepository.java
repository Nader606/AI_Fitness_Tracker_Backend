package com.nader.fit.fitapp.repository;

import com.nader.fit.fitapp.domain.Exercise;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ExerciseRepository extends JpaRepository<Exercise, String>, JpaSpecificationExecutor<Exercise> {

    List<Exercise> findByDeletedAtIsNull();

    @Query("SELECT e FROM Exercise e WHERE e.deletedAt IS NULL AND " +
            "(LOWER(e.name) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(e.description) LIKE LOWER(CONCAT('%', :query, '%')))")
    List<Exercise> searchByNameOrDescription(@Param("query") String query);

    @Query(value = "SELECT * FROM exercises e WHERE e.deleted_at IS NULL AND " +
            "(:muscleGroups::jsonb IS NULL OR e.muscle_groups ?| array[:muscleGroups]) AND " +
            "(:equipment::jsonb IS NULL OR e.equipment ?| array[:equipment]) AND " +
            "(:difficulty IS NULL OR e.difficulty = CAST(:difficulty AS varchar)) AND " +
            "(:category IS NULL OR e.category = :category)",
            nativeQuery = true)
    List<Exercise> findByFiltersNative(
            @Param("muscleGroups") String[] muscleGroups,
            @Param("equipment") List<String[]> equipment,
            @Param("difficulty") String difficulty,
            @Param("category") String category
    );

    // Simplified version for your current ExerciseService
    @Query("SELECT e FROM Exercise e WHERE e.deletedAt IS NULL AND " +
            "(:difficulty IS NULL OR e.difficulty = :difficulty) AND " +
            "(:category IS NULL OR e.category = :category)")
    List<Exercise> findByFilters(
            @Param("difficulty") String difficulty,
            @Param("category") String category
    );

    List<Exercise> findByDifficultyAndDeletedAtIsNull(String difficulty);

    List<Exercise> findByCategoryAndDeletedAtIsNull(String category);

    // Custom query for muscle group search using JSONB
    @Query(value = "SELECT * FROM exercises WHERE deleted_at IS NULL AND " +
            "muscle_groups @> CAST(:muscleGroup AS jsonb)",
            nativeQuery = true)
    List<Exercise> findByMuscleGroupContains(@Param("muscleGroup") String muscleGroup);


}