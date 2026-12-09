package dev.alim.habittracker.repository;

import dev.alim.habittracker.entity.Habit;
import java.util.Optional; //Исправил момент с импортом, до этого был от Hibernate
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Set;

public interface HabitRepository extends JpaRepository<Habit,Long> {

    List<Habit> findAllByUser_Id(Long userId);

    Optional<Habit> findByIdAndUser_Id(Long id, Long userId);

    boolean existsByIdAndUser_Id(Long id, Long user_id);

    @Modifying(
            flushAutomatically = true,
            clearAutomatically = true
    )
    @Query(value = """
        UPDATE habits
        SET user_id = :userId
        WHERE id IN (:habitIds)
          AND user_id IS NULL
        """, nativeQuery = true)
    int assignUnownedHabitsToUser(
            @Param("userId") Long userId,
            @Param("habitIds") Set<Long> habitIds
    );

}
