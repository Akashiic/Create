package com.akashic.modern.world.item;

import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import net.minecraft.util.ResourceLocation;

import com.akashic.modern.core.Holder;
import com.akashic.modern.sounds.SoundEvent;
import com.akashic.modern.world.item.crafting.Ingredient;

/** Material de armadura. {@link ArmorMaterials#toLegacy} dá o equivalente do 1.7.10. */
public record ArmorMaterial(Map<ArmorSlots.Type, Integer> defense, int enchantmentValue, Holder<SoundEvent> equipSound,
    Supplier<Ingredient> repairIngredient, List<Layer> layers, float toughness, float knockbackResistance) {

    public int getDefense(ArmorSlots.Type type) {
        return defense.getOrDefault(type, 0);
    }

    /** Textura vestida. O nome dela é {@code <nome>_layer_1} no corpo e {@code <nome>_layer_2} nas pernas. */
    public static final class Layer {

        private final ResourceLocation outer, inner;
        private final boolean dyeable;

        public Layer(ResourceLocation name) {
            this(name, "", false);
        }

        public Layer(ResourceLocation name, String suffix, boolean dyeable) {
            this.outer = texture(name, suffix, false);
            this.inner = texture(name, suffix, true);
            this.dyeable = dyeable;
        }

        private static ResourceLocation texture(ResourceLocation name, String suffix, boolean innerModel) {
            return new ResourceLocation(
                name.getResourceDomain(),
                "textures/models/armor/" + name.getResourcePath() + "_layer_" + (innerModel ? 2 : 1) + suffix + ".png");
        }

        public ResourceLocation texture(boolean innerModel) {
            return innerModel ? inner : outer;
        }

        public boolean dyeable() {
            return dyeable;
        }
    }
}
