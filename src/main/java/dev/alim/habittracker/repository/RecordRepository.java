package dev.alim.habittracker.repository;

import dev.alim.habittracker.entity.Record;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface RecordRepository extends JpaRepository<Record,Long> {

    Optional<Record> findByIdAndHabit_User_Id(Long id, Long userId);

    List<Record> findByHabit_IdAndHabit_User_Id(Long habitId, Long userId);

    List<Record> findAllByHabit_User_Id(Long userId);

    boolean existsByHabit_IdAndDate(Long habitId, LocalDate date);

    ///проверка, которая исключает ID обновляемой записи
    boolean existsByHabit_IdAndDateAndIdNot(Long habitId, LocalDate date, Long recordId);

    List<Record> findAllByDateAndHabit_User_Id(LocalDate date, Long userId);

    @Query("""
        SELECT r
        FROM Record r
        WHERE r.date BETWEEN :startDate AND :endDate
        AND r.habit.user.id = :userId
        ORDER BY r.date ASC
    """)
    List<Record> findAllRecordsByPeriodAndUser_Id(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("userId") Long userId
    );


    List<Record> findByHabit_IdAndHabit_User_IdOrderByDateDesc(Long habitId, Long userId);   //В аннотации r.habit , а не r.habit_id т.к.
                                                                // DataJpa работает с сущностями java, а не БД

}
