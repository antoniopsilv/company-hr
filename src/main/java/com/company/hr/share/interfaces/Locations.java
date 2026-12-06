package com.company.hr.share.interfaces;

import java.net.URI;
import java.util.UUID;

import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

/** Monta o cabeçalho {@code Location} do recurso criado: a URL da requisição atual + {@code /{id}}. */
public final class Locations {

    private Locations() {
    }

    public static URI of(UUID id) {
        return ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(id).toUri();
    }
}
