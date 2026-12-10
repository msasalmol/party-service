package com.tmf.bss.party.common;

import java.beans.PropertyEditorSupport;
import java.util.UUID;
import java.util.regex.Pattern;

public class StrictUuidEditor extends PropertyEditorSupport {

    private static final Pattern UUID_PATTERN = Pattern.compile(
            "^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$");

    @Override
    public void setAsText(String text) {
        if (text == null || !UUID_PATTERN.matcher(text).matches()) {
            throw new IllegalArgumentException("Invalid UUID: " + text);
        }
        setValue(UUID.fromString(text));
    }
}
