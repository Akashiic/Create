package net.createmod.catnip.components;

import com.akashic.modern.core.component.DataComponentType;
import com.akashic.modern.core.component.DataComponents;
import com.akashic.modern.core.component.TypedDataComponent;
import net.minecraft.item.ItemStack;

public class ComponentProcessors {
	public static ItemStack withUnsafeComponentsDiscarded(ItemStack stack) {
		if (stack.getComponentsPatch().isEmpty())
			return stack;
		ItemStack copy = stack.copy();
		stack.getComponents()
			.stream()
			.filter(ComponentProcessors::isUnsafeItemComponent)
			.map(TypedDataComponent::type)
			.forEach(copy::remove);
		return copy;
	}

	public static boolean isUnsafeItemComponent(TypedDataComponent<?> component) {
		return isUnsafeItemComponent(component.type());
	}

	public static boolean isUnsafeItemComponent(DataComponentType<?> component) {
		if (component.equals(DataComponents.ENCHANTMENTS))
			return false;
		if (component.equals(DataComponents.POTION_CONTENTS))
			return false;
		if (component.equals(DataComponents.DAMAGE))
			return false;
		return !component.equals(DataComponents.CUSTOM_NAME);
	}
}
