package dev.alim.habittracker.mapper;

import dev.alim.habittracker.dto.RecordDto.RecordResponseDto;
import dev.alim.habittracker.entity.RecordEntity;
import org.springframework.stereotype.Component;

@Component
public class RecordMapper {

    public RecordResponseDto mapRecordToRecordResponseDto(RecordEntity recordEntity){
        return new RecordResponseDto(
                recordEntity.getId(),
                recordEntity.getHabit().getId(),
                recordEntity.getDate()
        );
    }
}
