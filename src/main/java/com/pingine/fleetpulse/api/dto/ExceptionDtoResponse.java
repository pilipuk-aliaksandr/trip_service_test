package com.pingine.fleetpulse.api.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.pingine.fleetpulse.domain.exception.ExceptionContext;
import lombok.Value;
import java.util.List;

@Value
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ExceptionDtoResponse {
    String code;
    List<ExceptionContext> contexts;
    String rootCause;
}