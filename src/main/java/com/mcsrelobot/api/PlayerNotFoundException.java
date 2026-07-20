package com.mcsrelobot.api;

/** Thrown when the MCSR Ranked API reports that a user does not exist. */
public class PlayerNotFoundException extends RuntimeException {

    public PlayerNotFoundException(String name) {
        super("MCSR Ranked user not found: " + name);
    }
}
