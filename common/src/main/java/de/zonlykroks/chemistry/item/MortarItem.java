package de.zonlykroks.chemistry.item;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;

public class MortarItem extends Item {
	public MortarItem(Properties properties) {
		super(properties);
	}

	// Fabric API
	public @Nullable ItemStackTemplate getCraftingRemainder(@NonNull ItemStack stack) {
		if (stack.getDamageValue() >= stack.getMaxDamage() - 1) {
			return null;
		}
		ItemStack worn = stack.copyWithCount(1);
		worn.setDamageValue(stack.getDamageValue() + 1);
		return ItemStackTemplate.fromNonEmptyStack(worn);
	}

	// NeoForge
	public @Nullable ItemStackTemplate getCraftingRemainder(ItemInstance instance) {
		return getCraftingRemainder(instance instanceof ItemStackTemplate template ? template.create() : (ItemStack) instance);
	}
}
