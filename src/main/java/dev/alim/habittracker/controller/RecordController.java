package dev.alim.habittracker.controller;


import dev.alim.habittracker.dto.recordDto.RecordRequestDto;
import dev.alim.habittracker.dto.recordDto.RecordResponseDto;
import dev.alim.habittracker.security.AppUserDetails;
import dev.alim.habittracker.service.RecordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@Tag(
        name = "Records",
        description = "Records management API"
)
@RestController
@RequestMapping("/api")
@SecurityRequirement(name = "bearerAuth")
public class RecordController {

    private final RecordService recordService;
    private static final Logger log = LoggerFactory.getLogger(RecordService.class);

    public RecordController(RecordService recordService) {
        this.recordService = recordService;
    }


    @Operation(
            summary = "Get all records",
            description = "Returns all records of completed habits"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Records successfully retrieved"
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "User is not authenticated"
            )
    })
    @GetMapping("/habits/records")
    public ResponseEntity<List<RecordResponseDto>> getAllRecords(
            @AuthenticationPrincipal AppUserDetails userDetails
            ){
        log.info("Called getAllRecords");

        return ResponseEntity.status(HttpStatus.OK).body(recordService.findAllRecords(userDetails.getId()));
    }

    @Operation(
            summary = "Get records by Id",
            description = "Returns records of completed habits by Id"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Records successfully retrieved"
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "User is not authenticated"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Records not found"
            )
    })
    @GetMapping("/habits/{habitId}/records")
    public ResponseEntity<List<RecordResponseDto>> getRecordsById(
            @PathVariable("habitId") Long habitId,
            @AuthenticationPrincipal AppUserDetails userDetails
    ){
        log.info("Called getRecordById: id = {}", habitId);
        return ResponseEntity.status(HttpStatus.OK).body(recordService
                .findRecordsByHabitId(habitId, userDetails.getId())); // в сервисе сделать методы
    }


    @Operation(
            summary = "Create record",
            description = "Create record of habit"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Record successfully created"
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "User is not authenticated"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Bad request to make record"
            )
    })
    @PostMapping("/habits/{habitId}/records")
    public ResponseEntity<RecordResponseDto> postRecord(
            @PathVariable("habitId") Long habitId,
            @AuthenticationPrincipal AppUserDetails userDetails
    ){
        log.info("Called postRecord");
        return ResponseEntity.status(HttpStatus.CREATED).body(recordService
                .createRecord(habitId, userDetails.getId()));
    }


    @Operation(
            summary = "Update record",
            description = "Update already existed record"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Record successfully updated"
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "User is not authenticated"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Record not found"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Bad request to update record"
            )
    })
    @PutMapping("/habits/{recordId}/records")
    public ResponseEntity<RecordResponseDto> updateRecord(
            @PathVariable("recordId") Long id,
            @Valid @RequestBody RecordRequestDto recordToUpdate,
            @AuthenticationPrincipal AppUserDetails userDetails
    ){
        log.info("Called updateRecord: id = {} ", id);
        return ResponseEntity.status(HttpStatus.OK).body(recordService
                .updateRecord(id, recordToUpdate, userDetails.getId()));
    }


    @Operation(
            summary = "Delete record",
            description = "Delete record"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "204",
                    description = "Records successfully deleted"
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "User is not authenticated"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Record not found"
            )
    })
    @DeleteMapping("/habits/{recordId}/records")
    public ResponseEntity<Void> deleteRecord(
            @PathVariable("recordId") Long id,
            @AuthenticationPrincipal AppUserDetails userDetails
    ){
        log.info("Called deleteRecord: id = {}", id);
        recordService.deleteRecord(id, userDetails.getId());
        return ResponseEntity.status(HttpStatus.OK).build();
    }
}
