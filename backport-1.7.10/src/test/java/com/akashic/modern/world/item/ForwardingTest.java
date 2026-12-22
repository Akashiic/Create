package com.akashic.modern.world.item;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Os quatro tipos de item herdam de classes diferentes do 1.7.10 e por isso repetem o mesmo encaminhamento. Uma correção
 * feita em um só deles passaria despercebida.
 */
class ForwardingTest {

    private static final String START = "    // Encaminhamento do 1.7.10.";

    private static String section(String name) throws IOException {
        String code = Files.readString(Path.of("src/main/java/com/akashic/modern/world/item", name + ".java"));
        return code.substring(code.indexOf(START));
    }

    @ParameterizedTest
    @ValueSource(strings = { "ArmorItem", "BlockItem", "SwordItem" })
    void sameAsModernItem(String name) throws IOException {
        assertEquals(section("ModernItem"), section(name));
    }
}
