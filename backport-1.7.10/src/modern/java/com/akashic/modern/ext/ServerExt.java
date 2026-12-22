package com.akashic.modern.ext;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.management.ServerConfigurationManager;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.DimensionManager;

import com.akashic.modern.commands.Commands;
import com.akashic.modern.core.RegistryAccess;
import com.akashic.modern.resources.ResourceKey;
import com.akashic.modern.world.item.crafting.RecipeManager;
import com.akashic.modern.world.level.Dimensions;

/** Métodos do jogo moderno acrescentados a {@link MinecraftServer}. */
public interface ServerExt {

    private MinecraftServer self() {
        return (MinecraftServer) this;
    }

    /** O mundo da dimensão, ou {@code null} se ele não estiver carregado. */
    default WorldServer getLevel(ResourceKey<World> dimension) {
        Integer id = Dimensions.id(dimension);
        return id == null ? null : DimensionManager.getWorld(id);
    }

    /**
     * O mundo da dimensão, carregado se for preciso. O 1.7.10 descarrega as dimensões vazias, e no jogo moderno todas
     * estão sempre no ar. Só para quem vai mexer no outro mundo: quem só pergunta todo tick usa {@link #getLevel}, para
     * não o carregar e descarregar sem parar.
     *
     * @return {@code null} se a dimensão não existe
     */
    default WorldServer loadLevel(ResourceKey<World> dimension) {
        Integer id = Dimensions.id(dimension);
        return id == null || !DimensionManager.isDimensionRegistered(id) ? null : self().worldServerForDimension(id);
    }

    /** Se é permitido ir a este mundo. */
    default boolean isLevelEnabled(World level) {
        return level.provider.dimensionId != -1 || self().getAllowNether();
    }

    default WorldServer overworld() {
        return DimensionManager.getWorld(0);
    }

    default Iterable<WorldServer> getAllLevels() {
        return java.util.List.of(DimensionManager.getWorlds());
    }

    default ServerConfigurationManager getPlayerList() {
        return self().getConfigurationManager();
    }

    default RegistryAccess registryAccess() {
        return RegistryAccess.GLOBAL;
    }

    default int getTickCount() {
        return self().getTickCounter();
    }

    default Commands getCommands() {
        return Commands.server();
    }

    default RecipeManager getRecipeManager() {
        return RecipeManager.get();
    }
}
