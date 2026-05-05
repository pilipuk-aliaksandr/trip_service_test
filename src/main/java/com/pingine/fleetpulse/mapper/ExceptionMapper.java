package com.pingine.fleetpulse.mapper;

import com.pingine.fleetpulse.api.dto.ExceptionDtoResponse;
import com.pingine.fleetpulse.domain.exception.BaseApplicationException;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
public class ExceptionMapper {

    public ExceptionDtoResponse toExceptionDto(BaseApplicationException e) {
        if (e.getCause() == null) {
            return new ExceptionDtoResponse(e.getCode(), List.of(e.getExceptionContext()), null);
        } else {
            return new ExceptionDtoResponse(e.getCode(), List.of(e.getExceptionContext()), e.getCause().toString());
        }
    }
}