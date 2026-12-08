package com.coloredsekai.dashboard.application.exception;

public class PositionAlreadyTakenException extends RuntimeException {

    public PositionAlreadyTakenException(int position) {
        super("Position already taken by an active habit: " + position);
    }
}
