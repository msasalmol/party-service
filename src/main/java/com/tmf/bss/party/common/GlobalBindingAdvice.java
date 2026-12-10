package com.tmf.bss.party.common;

import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.InitBinder;

import java.util.UUID;

@ControllerAdvice
public class GlobalBindingAdvice {

    // Applies to every controller: all UUID path variables and query params use strict parsing
    @InitBinder
    public void registerStrictUuidEditor(WebDataBinder binder) {
        binder.registerCustomEditor(UUID.class, new StrictUuidEditor());
    }
}