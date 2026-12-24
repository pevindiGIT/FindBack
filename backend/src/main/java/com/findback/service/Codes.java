package com.findback.service;

import com.findback.exception.BadRequestException;

import java.util.Locale;

// Validates and normalises public codes such as FB001 and CL001.
final class Codes {

    private Codes() {
    }

    static String item(String code) {
        return normalise(code, "FB", "item");
    }

    static String claim(String code) {
        return normalise(code, "CL", "claim");
    }

    private static String normalise(String code, String prefix, String what) {

        String value = code == null ? "" : code.trim().toUpperCase(Locale.ROOT);

        if (!value.matches(prefix + "\\d+")) {
            throw new BadRequestException("Invalid " + what
                    + " code format (expected e.g. " + prefix + "001).");
        }

        return value;
    }
}
