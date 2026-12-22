package com.akashic.modern.mixin.compat;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;

import com.akashic.modern.neoforge.capabilities.LegacyItemAccess;
import com.akashic.modern.neoforge.capabilities.LegacyItemView;
import com.akashic.modern.world.level.block.entity.ModernBlockEntity;

/** Faz as entidades do Create com capacidade de itens serem inventários do 1.7.10. As subclasses herdam. */
@Pseudo
@Mixin(
    remap = false,
    targets = {
        "com.simibubi.create.content.contraptions.actors.psi.PortableItemInterfaceBlockEntity",
        "com.simibubi.create.content.equipment.toolbox.ToolboxBlockEntity",
        "com.simibubi.create.content.fluids.drain.ItemDrainBlockEntity",
        "com.simibubi.create.content.kinetics.belt.BeltBlockEntity",
        "com.simibubi.create.content.kinetics.crafter.MechanicalCrafterBlockEntity",
        "com.simibubi.create.content.kinetics.crusher.CrushingWheelControllerBlockEntity",
        "com.simibubi.create.content.kinetics.deployer.DeployerBlockEntity",
        "com.simibubi.create.content.kinetics.millstone.MillstoneBlockEntity",
        "com.simibubi.create.content.kinetics.saw.SawBlockEntity",
        "com.simibubi.create.content.logistics.chute.ChuteBlockEntity",
        "com.simibubi.create.content.logistics.crate.CreativeCrateBlockEntity",
        "com.simibubi.create.content.logistics.depot.DepotBlockEntity",
        "com.simibubi.create.content.logistics.depot.EjectorBlockEntity",
        "com.simibubi.create.content.logistics.packagePort.frogport.FrogportBlockEntity",
        "com.simibubi.create.content.logistics.packagePort.postbox.PostboxBlockEntity",
        "com.simibubi.create.content.logistics.packager.PackagerBlockEntity",
        "com.simibubi.create.content.logistics.stockTicker.StockTickerBlockEntity",
        "com.simibubi.create.content.logistics.tunnel.BeltTunnelBlockEntity",
        "com.simibubi.create.content.logistics.vault.ItemVaultBlockEntity",
        "com.simibubi.create.content.processing.basin.BasinBlockEntity",
        "com.simibubi.create.content.trains.station.StationBlockEntity" })
public abstract class ItemProviderMixin implements LegacyItemAccess {

    @Unique
    private LegacyItemView create$items;

    @Override
    public LegacyItemView port$items() {
        if (create$items == null) create$items = new LegacyItemView((ModernBlockEntity) (Object) this);
        return create$items;
    }
}
