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
                "event.ScoreboardPacketsMixin",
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
                "advancement.StatisticsFileMixin",
                "advancement.StatFileWriterMixin",
                "advancement.ServerPlayerMixin",
                "item.EnchantmentMixin",
                "item.EnchantingTableMixin",
                "item.EnchantmentHelperMixin",
                "item.PreviousEquipmentAccessor",
                "item.UnbreakableMixin",
                "item.UseEffectsMixin",
                "item.WornAttributesMixin",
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
                "entity.PistonMixin",
                "neostates.WaterBucketsMixin",
                "neostates.WaterTicksMixin",
                "neostates.WaterRangeMixin",
                "entity.PigZombieMixin",
                "entity.ServerRangeMixin",
                "entity.PistonMixin",
                "neostates.WaterBucketsMixin",
                "neostates.WaterTicksMixin"));
        if (FMLLaunchHandler.side()
            .isClient()) mixins.addAll(
                List.of(
                    "accessor.BlockAtlasAccessor",
                    "accessor.TessellatorAccessor",
                    "accessor.WorldPassAccessor",
                    "advancement.AchievementScreenMixin",
                    "advancement.ClientStatsMixin",
                    "advancement.ToastMixin",
                    "client.AuraRendererMixin",
                    "client.EntityRendererMixin",
                    "client.ModelBipedMixin",
                    "client.RenderGlobalMixin",
                    "client.RenderItemMixin",
                    "client.RenderLivingMixin",
                    "client.RenderManagerMixin",
                    "client.RenderMixin",
                    "client.RendererLivingEntityMixin",
                    "client.SoundHandlerMixin",
                    "client.SoundManagerMixin",
                    "client.TextureAtlasSpriteMixin",
                    "entity.ClientLevelMixin",
                    "event.client.ClientConnectionMixin",
                    "event.client.GameRendererMixin",
                    "event.client.HandRendererMixin",
                    "event.client.MinecraftMixin",
                    "event.client.MultiPlayerGameModeMixin",
                    "event.client.PlayerRendererMixin",
                    "event.client.ScreenMixin",
                    "ext.ContainerScreenMixin",
                    "ext.FontMixin",
                    "ext.GameModeMixin",
                    "ext.GameRendererMixin",
                    "ext.HandRendererMixin",
                    "ext.HudMixin",
                    "ext.KeyMappingMixin",
                    "ext.LivingRenderMixin",
                    "ext.MinecraftMixin",
                    "ext.ModelBoxMixin",
                    "ext.OptionsMixin",
                    "ext.ParticleEngineMixin",
                    "ext.RenderMixin",
                    "ext.ScreenMixin",
                    "ext.TextureManagerMixin",
                    "ext.TextureMapMixin",
                    "item.DurabilityBarMixin",
                    "item.EquipAnimationMixin"));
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
