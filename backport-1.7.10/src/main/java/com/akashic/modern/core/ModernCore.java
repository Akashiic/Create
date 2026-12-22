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

    @Override
    public String getMixinConfig() {
        return "mixins.create.early.json";
    }

    @Override
    public List<String> getMixins(Set<String> loadedCoreMods) {
        List<String> mixins = new ArrayList<>(
            List.of(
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
                "entity.ServerRangeMixin",
                "entity.PistonMixin"));
        if (FMLLaunchHandler.side()
            .isClient()) mixins.addAll(List.of("entity.ClientLevelMixin", "client.SoundManagerMixin", "client.EntityRendererMixin", "client.RenderMixin", "client.RenderLivingMixin", "client.RendererLivingEntityMixin", "client.AuraRendererMixin", "client.SoundHandlerMixin", "ext.ParticleEngineMixin", "ext.TextureManagerMixin", "client.RenderItemMixin", "client.TextureAtlasSpriteMixin", "client.ModelBipedMixin", "client.RenderManagerMixin", "ext.HandRendererMixin", "ext.LivingRenderMixin", "ext.RenderMixin", "ext.ModelBoxMixin", "client.RenderGlobalMixin", "ext.OptionsMixin", "ext.GameRendererMixin", "ext.HudMixin", "ext.ContainerScreenMixin", "ext.ScreenMixin", "ext.KeyMappingMixin", "ext.FontMixin", "ext.MinecraftMixin", "ext.GameModeMixin"));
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
