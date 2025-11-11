package com.example.sms.cli;

import com.example.sms.exception.InvalidDataException;

import java.util.List;
import java.util.UUID;

/**
 * Small helper utilities for parsing CLI options.
 */
public final class CommandUtils {

    private CommandUtils() {
    }

    public static String requireOption(List<String> tokens, String option) {
        int index = tokens.indexOf(option);
        if (index < 0 || index == tokens.size() - 1) {
            throw new InvalidDataException("Missing value for option " + option);
        }
        tokens.remove(index);
        return tokens.remove(index);
    }

    public static String optionalOption(List<String> tokens, String option) {
        int index = tokens.indexOf(option);
        if (index < 0) {
            return null;
        }
        if (index == tokens.size() - 1) {
            throw new InvalidDataException("Missing value for option " + option);
        }
        tokens.remove(index);
        return tokens.remove(index);
    }

    public static boolean hasFlag(List<String> tokens, String flag) {
        return tokens.remove(flag);
    }

    public static UUID parseUuid(String value) {
        try {
            return UUID.fromString(value);
        } catch (IllegalArgumentException e) {
            throw new InvalidDataException("Invalid UUID: " + value);
        }
    }
}
