package dev.alim.habittracker.exception;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private final static Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);


    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponseDto> handleGeneralServerException(
            Exception e
    ){
        log.error("Handle GeneralServerException ", e);

        var errorDto = new ErrorResponseDto(
                "Server error",
                e.getMessage(),
                LocalDateTime.now()
        );
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorDto);
    }


    @ExceptionHandler(HabitNotFoundException.class)
    public ResponseEntity<ErrorResponseDto> handleHabitNotFoundException(
            HabitNotFoundException e
    ){
        log.error("Handle HabitNotFoundException: ",  e);

        var errorDto = new ErrorResponseDto(
                "Habit not found",
                e.getMessage(),
                LocalDateTime.now()
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorDto);
    }

    @ExceptionHandler(RecordNotFoundException.class)
    public ResponseEntity<ErrorResponseDto> handleRecordNotFoundException(
            RecordNotFoundException e
    ){
        log.error("Handle RecordNotFoundException: ", e);

        var errorDto = new ErrorResponseDto(
                "Record not found",
                e.getMessage(),
                LocalDateTime.now()
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorDto);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponseDto> handleIllegalArgumentException(
            IllegalArgumentException e
    ){
        log.error("Handle IllegalArgumentException ", e);

        var errorDto = new ErrorResponseDto(
                "Not correct information",
                e.getMessage(),
                LocalDateTime.now()
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorDto);
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ErrorResponseDto> handleIllegalStateException(
            IllegalStateException e
    ){
        log.error("Handle IllegalArgumentException ", e);

        var errorDto = new ErrorResponseDto(
                "Record already exist",
                e.getMessage(),
                LocalDateTime.now()
        );
        return ResponseEntity.status(HttpStatus.CONFLICT).body(errorDto);
    }

    @ExceptionHandler(exception = {
            HttpMessageNotReadableException.class
    })
    public ResponseEntity<ErrorResponseDto> handleHttpMessageException(
            HttpMessageNotReadableException e
    ){
        log.error("Handle httpMessageException ", e);
        var errorDto = new ErrorResponseDto(
                "Not correct input",
                e.getMessage(),
                LocalDateTime.now()
        );

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorDto);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponseDto> handleMethodArgumentNotValidException(
            MethodArgumentNotValidException e
    ) {
        log.error("Handle methodArgumentNotValidException ", e);
        var errorDto = new ErrorResponseDto(
                "Not correct input",
                e.getMessage(),
                LocalDateTime.now()
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorDto);
    }

    @ExceptionHandler(UserAlreadyExistsException.class)
    public ResponseEntity<ErrorResponseDto> handleUserAlreadyExistsException(
            UserAlreadyExistsException e
    ){
        log.error("Handle UserAlreadyExists ", e);
        var errorDto = new ErrorResponseDto(
                "User Already exists",
                e.getMessage(),
                LocalDateTime.now()
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorDto);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponseDto> handleAuthenticationException(
            AuthenticationException e
    ){
        log.error("Handle AuthenticationException");
        var errorDto = new ErrorResponseDto(
                "Invalid username or password",
                e.getMessage(),
                LocalDateTime.now()
        );
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorDto);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponseDto> handleDataIntegrityViolationException(
            DataIntegrityViolationException e
    ){
        log.error("Handle DataIntegrityViolationException");
        var errorDto = new ErrorResponseDto(
                "Invalid data input",
                e.getMessage(),
                LocalDateTime.now()
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorDto);
    }

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<ErrorResponseDto> handleUsernameNotFoundException(
            UserNotFoundException e
    ){
        log.error("Handle UserNotFoundException");

        var responseDto = new ErrorResponseDto(
                "User not found",
                e.getMessage(),
                LocalDateTime.now()
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(responseDto);
    }

}
