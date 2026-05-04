package com.pingine.fleetpulse.domain.exception;

import lombok.Getter;
import org.slf4j.event.Level;
import static java.util.stream.Stream.ofNullable;

@Getter
public class BaseApplicationException extends RuntimeException {
    private final ExceptionContext exceptionContext;
    private final String code;
    private final Level level;

    private static final String parametrizedMessage = "Code: %s, params: [%s]";

    protected BaseApplicationException(ExceptionContext exceptionContext, String code, Level level, Throwable cause) {
        super(createSuperMessage(exceptionContext), cause);
        this.exceptionContext = exceptionContext;
        this.code = code;
        this.level = level;
    }

    private static String createSuperMessage(ExceptionContext exceptionContext) {
        return ofNullable(exceptionContext.getParameters())
                .map(parameters -> String.format("Code: %s, params: [%s]", exceptionContext.getCode(), parameters)).toString();
    }
}