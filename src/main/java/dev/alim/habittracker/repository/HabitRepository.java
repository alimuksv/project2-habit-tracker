package dev.alim.habittracker.repository;

import dev.alim.habittracker.entity.Habit;
import java.util.Optional; //Исправил момент с импортом, до этого был от Hibernate
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HabitRepository extends JpaRepository<Habit,Long> {

    List<Habit> findAllByUser_Id(Long userId);

    Optional<Habit> findByIdAndUser_Id(Long id, Long userId);

    boolean existsByIdAndUser_Id(Long id, Long user_id);
}
