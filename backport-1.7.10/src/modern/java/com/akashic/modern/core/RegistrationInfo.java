package com.akashic.modern.core;

/** De onde veio um objeto registrado. No 1.7.10 não há pacotes de dados que mudem isso, então só existe um caso. */
public record RegistrationInfo() {

    public static final RegistrationInfo BUILT_IN = new RegistrationInfo();
}
