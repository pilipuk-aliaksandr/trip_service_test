package com.pingine.fleetpulse.api;

import com.pingine.fleetpulse.api.dto.ExceptionDtoResponse;
import com.pingine.fleetpulse.domain.exception.BaseApplicationException;
import com.pingine.fleetpulse.mapper.ExceptionMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Slf4j
@RequiredArgsConstructor
public class GlobalExceptionHandler {

    private final ExceptionMapper exceptionMapper;

    @ExceptionHandler(BaseApplicationException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ExceptionDtoResponse handleNotFound(BaseApplicationException e) {

        switch (e.getLevel()) {
            case ERROR:
                log.error("[ERROR] {}", e.getMessage(), e);
            case DEBUG:
                log.debug("[DEBUG] {}", e.getMessage());
            default:
                log.info("[INFO] {}", e.getMessage());
        }

        return exceptionMapper.toExceptionDto(e);
    }
}