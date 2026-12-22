package com.akashic.modern.core;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.gtnewhorizon.gtnhmixins.IEarlyMixinLoader;

import cpw.mods.fml.relauncher.FMLLaunchHandler;
import cpw.mods.fml.relauncher.IFMLLoadingPlugin;

/** Entrega ao UniMixins os mixins que precisam existir antes de as classes do jogo carregarem. */
@IFMLLoadingPlugin.MCVersion("1.7.10")
@IFMLLoadingPlugin.Name("Create")
public class ModernCore implements IFMLLoadingPlugin, IEarlyMixinLoader {

    /** Se a NeoStates está na instalação. É perguntado antes de o jogo carregar, então não pode carregar classe dela. */
    static boolean hasNeoStates() {
        return ModernCore.class.getClassLoader()
            .getResource("com/akashic/neostates/api/NeoStates.class") != null;
    }

    @Override
    public String getMixinConfig() {
        return "mixins.create.early.json";
    }

    @Override
    public List<String> getMixins(Set<String> loadedCoreMods) {
        List<String> mixins = new ArrayList<>(
            List.of(
                "compat.HopperMixin",
                "compat.ItemProviderMixin",
                "compat.FluidProviderMixin",
                "ext.BlockGetterMixin",
                "ext.LevelMixin",
                "ext.EntityMixin",
                "ext.PlayerMixin",
                "ext.ItemStackMixin",
                "ext.BlockEntityMixin",
                "ext.CompoundTagMixin",
                "ext.BlockMixin",
                "ext.ResourceLocationMixin",
                "ext.FluidMixin",
                "ext.ItemMixin",
                "ext.PlayerListMixin",
                "ext.FallingBlockMixin",
                "ext.FireworkMixin",
                "ext.HorseMixin",
                "ext.MobMixin",
                "ext.MinecartFurnaceMixin",
                "ext.MinecartMixin",
                "ext.NetherPortalMixin",
                "ext.PotionEntityMixin",
                "ext.SignMixin",
                "ext.DamageSourceMixin",
                "ext.FishingHookMixin",
                "ext.FireballMixin",
                "ext.ArrowMixin",
                "ext.ThrowableMixin",
                "ext.ProjectileDispenseMixin",
                "ext.LivingEntityMixin",
                "ext.AttributeInstanceMixin",
                "ext.AttributeMixin",
                "ext.MobEffectInstanceMixin",
                "ext.MobEffectMixin",
                "ext.ServerMixin",
                "ext.SlotMixin",
                "ext.ItemEntityMixin",
                "ext.InventoryMixin",
                "ext.ListTagMixin",
                "ext.TagMixin",
                "ext.ServerConnectionMixin",
                "accessor.MapColorAccessor",
                "TileEntityMixin",
                "ChunkMixin",
                "SelfTurningBlockMixin",
                "StructurePlacingMixin",
                "WorldMixin",
                "ExplosionMixin",
                "WorldServerMixin",
                "fluid.EntityMixin",
                "fluid.LivingEntityMixin",
                "fluid.SwimGoalMixin",
                "fluid.ItemEntityMixin",
                "fluid.FlowingLiquidMixin",
                "fluid.LiquidMixin",
                "event.ChunkMixin",
                "event.LevelMixin",
                "event.EntityMixin",
                "event.LivingEntityMixin",
                "event.MobMixin",
                "event.PathfinderMobMixin",
                "event.MonsterMixin",
                "event.ZombifiedPiglinMixin",
                "event.TargetGoalMixin",
                "event.ThrowableMixin",
                "event.FireballMixin",
                "event.ArrowMixin",
                "event.PlayerMixin",
                "event.GameModeMixin",
                "event.ServerConnectionMixin",
                "entity.EntityMixin",
                "entity.PlayerMixin",
                "entity.ServerPlayerMixin",
                "entity.PlayerListMixin",
                "entity.LevelMixin",
                "entity.EntityTrackerEntryMixin",
                "entity.EntityListMixin",
                "entity.RailUsersMixin",
                "entity.RailMixin",
                "entity.MinecartMixin",
                "entity.PigZombieMixin",
                "entity.PistonMixin"));
        if (hasNeoStates())
            mixins.addAll(List.of("neostates.WaterBucketsMixin", "neostates.WaterTicksMixin"));
        if (FMLLaunchHandler.side()
            .isClient()) mixins.addAll(List.of("ext.TextureMapMixin", "accessor.TessellatorAccessor", "accessor.BlockAtlasAccessor", "accessor.WorldPassAccessor", "client.SoundManagerMixin", "client.SoundHandlerMixin", "ext.TextureManagerMixin", "client.RenderItemMixin", "client.TextureAtlasSpriteMixin", "client.ModelBipedMixin", "client.RenderManagerMixin", "ext.HandRendererMixin", "ext.LivingRenderMixin", "ext.RenderMixin", "ext.ModelBoxMixin", "client.RenderGlobalMixin", "ext.OptionsMixin", "ext.GameRendererMixin", "ext.HudMixin", "ext.ContainerScreenMixin", "ext.ScreenMixin", "ext.KeyMappingMixin", "ext.FontMixin", "ext.MinecraftMixin", "ext.GameModeMixin", "entity.ClientLevelMixin", "ext.ParticleEngineMixin", "event.client.MinecraftMixin", "event.client.MultiPlayerGameModeMixin", "event.client.ScreenMixin", "event.client.GameRendererMixin", "event.client.HandRendererMixin", "event.client.PlayerRendererMixin", "event.client.ClientConnectionMixin"));
        return mixins;
    }

    @Override
    public String[] getASMTransformerClass() {
        return new String[] { "com.akashic.modern.core.ModernKinds" };
    }

    @Override
    public String getModContainerClass() {
        return null;
    }

    @Override
    public String getSetupClass() {
        return null;
    }

    @Override
    public void injectData(Map<String, Object> data) {}

    @Override
    public String getAccessTransformerClass() {
        return null;
    }
}
