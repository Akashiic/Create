package com.akashic.modern.mixin.ext;

import java.util.List;

import net.minecraft.client.settings.KeyBinding;
import net.minecraft.util.IntHashMap;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.akashic.modern.client.ModernKeyMapping;
import com.akashic.modern.ext.KeyMappingExt;

/** Acrescenta {@link KeyMappingExt} à classe do jogo e deixa as ações do port dividirem teclas com as do jogo. */
@Mixin(KeyBinding.class)
public abstract class KeyMappingMixin implements KeyMappingExt {

    @Shadow
    @Final
    private static List<KeyBinding> keybindArray;

    @Shadow
    @Final
    private static IntHashMap hash;

    @Inject(method = "onTick", at = @At("HEAD"))
    private static void modern$click(int keyCode, CallbackInfo ci) {
        ModernKeyMapping.click(keyCode);
    }

    /** O índice guarda uma ação por tecla, e vale a última: as do port não podem ser essa. */
    @Inject(method = "resetKeyBindingArrayAndHash", at = @At("TAIL"))
    private static void modern$keepGameKeys(CallbackInfo ci) {
        for (KeyBinding key : keybindArray)
            if (!(key instanceof ModernKeyMapping)) hash.addKey(key.getKeyCode(), key);
    }
}
