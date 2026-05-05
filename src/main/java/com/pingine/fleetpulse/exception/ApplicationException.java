package com.pingine.fleetpulse.exception;

import com.pingine.fleetpulse.domain.exception.BaseApplicationException;
import com.pingine.fleetpulse.domain.exception.ExceptionContext;
import org.slf4j.event.Level;

public class ApplicationException extends BaseApplicationException {

    private static final String CODE = "NOT_FOUND_VEHICLE";

    protected ApplicationException(ExceptionContext exceptionContext, Level level) {
        super(exceptionContext, CODE, level, null);
    }

    public static ApplicationException create(ApplicationExceptionCode code, Object param) {
        return new ApplicationException(ExceptionContext.create(code.name()).add(code.getKey(), param), code.getLevel());
    }
}