package com.pingine.fleetpulse.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.slf4j.event.Level;

@RequiredArgsConstructor
@Getter
public enum ApplicationExceptionCode {
    NOT_FOUND_BY_ID(Level.INFO, "id", "type");

    private final Level level;
    private final String key;
    private final String type;
}