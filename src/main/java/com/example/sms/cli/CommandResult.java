package com.example.sms.cli;

/**
 * Represents the outcome of executing a CLI command.
 */
public class CommandResult {

    private final int statusCode;
    private final boolean exit;

    public CommandResult(int statusCode, boolean exit) {
        this.statusCode = statusCode;
        this.exit = exit;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public boolean shouldExit() {
        return exit;
    }

    public static CommandResult ok() {
        return new CommandResult(0, false);
    }

    public static CommandResult exit(int statusCode) {
        return new CommandResult(statusCode, true);
    }
}
