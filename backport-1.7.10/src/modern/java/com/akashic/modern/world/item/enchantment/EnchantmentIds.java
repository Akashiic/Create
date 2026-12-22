package com.akashic.modern.world.item.enchantment;

import java.io.File;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.common.config.Property;

import org.apache.logging.log4j.LogManager;

import cpw.mods.fml.common.Loader;

/**
 * Números dos encantamentos. O 1.7.10 grava o número e não o nome, então ele não pode mudar depois que o mundo tem
 * itens encantados: o escolhido na primeira vez fica no arquivo de configuração.
 */
final class EnchantmentIds {

    private static final String FILE = "create-ids.cfg";
    /** Onde procurar um livre. Os de baixo são do jogo e dos mods mais antigos. */
    private static final int FIRST = 150;

    private EnchantmentIds() {}

    static int of(ResourceLocation name) {
        Configuration config = new Configuration(
            new File(
                Loader.instance()
                    .getConfigDir(),
                FILE));
        Property property = config.get(
            "enchantments",
            name.toString(),
            -1,
            "Precisa ser igual no servidor e em todos os clientes. -1 escolhe um livre e o escreve aqui.");
        int id = property.getInt();
        if (!isFree(id)) {
            int chosen = free();
            if (id >= 0) LogManager.getLogger("Create")
                .error(
                    "O encantamento {} não pode ter o número {}, que já é de {}. Ficou com o {}; itens encantados antes perdem este encantamento",
                    name,
                    id,
                    id < Enchantment.enchantmentsList.length ? Enchantment.enchantmentsList[id].getName()
                        : "ninguém, porque passa do limite",
                    chosen);
            property.set(id = chosen);
        }
        if (config.hasChanged()) config.save();
        return id;
    }

    private static boolean isFree(int id) {
        return id >= 0 && id < Enchantment.enchantmentsList.length && Enchantment.enchantmentsList[id] == null;
    }

    private static int free() {
        for (int id = FIRST; id < Enchantment.enchantmentsList.length; id++) if (isFree(id)) return id;
        for (int id = FIRST - 1; id > 0; id--) if (isFree(id)) return id;
        throw new IllegalStateException("Não sobrou número para os encantamentos do Create");
    }
}
