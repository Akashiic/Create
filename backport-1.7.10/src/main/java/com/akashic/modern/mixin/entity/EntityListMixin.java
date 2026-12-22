package com.akashic.modern.mixin.entity;

import java.util.Map;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

import org.apache.logging.log4j.LogManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.world.entity.EntityType;
import com.akashic.modern.world.entity.PortEntity;
import com.akashic.modern.world.entity.Riding;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;

/** Cria as entidades do port pelo tipo delas, porque nem todas têm o construtor que o 1.7.10 procura. */
@Mixin(EntityList.class)
public abstract class EntityListMixin {

    @Shadow
    public static Map<String, Class<? extends Entity>> stringToClassMapping;

    @Unique
    private static EntityType<?> create$portType(String name) {
        Class<?> known = stringToClassMapping.get(name);
        return known != null && PortEntity.class.isAssignableFrom(known)
            ? BuiltInRegistries.ENTITY_TYPE.get(new ResourceLocation(name))
            : null;
    }

    @Inject(method = "createEntityByName", at = @At("HEAD"), cancellable = true)
    private static void create$byName(String name, World level, CallbackInfoReturnable<Entity> cir) {
        EntityType<?> type = create$portType(name);
        if (type != null) cir.setReturnValue(type.create(level));
    }

    @Inject(method = "createEntityFromNBT", at = @At("HEAD"), cancellable = true)
    private static void create$fromNbt(NBTTagCompound tag, World level, CallbackInfoReturnable<Entity> cir) {
        EntityType<?> type = create$portType(tag.getString("id"));
        if (type == null) return;
        Entity entity = type.create(level);
        try {
            if (entity != null) {
                entity.load(tag);
                Riding.rememberPassengers(entity, tag);
            }
        } catch (RuntimeException e) {
            LogManager.getLogger("Create")
                .error("A entidade " + tag.getString("id") + " não pôde ser lida e foi descartada", e);
            entity = null;
        }
        cir.setReturnValue(entity);
    }

    @ModifyReturnValue(method = "createEntityFromNBT", at = @At("RETURN"))
    private static Entity create$rememberRiders(Entity entity, @Local(argsOnly = true) NBTTagCompound tag) {
        if (entity != null) Riding.rememberPassengers(entity, tag);
        return entity;
    }
}
