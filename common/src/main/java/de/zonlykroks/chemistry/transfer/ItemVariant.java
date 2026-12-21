package de.zonlykroks.chemistry.transfer;

import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public record ItemVariant(Item item, DataComponentPatch components) {
	private static final ItemVariant BLANK = new ItemVariant(Items.AIR, DataComponentPatch.EMPTY);

	public static ItemVariant blank() {
		return BLANK;
	}

	public static ItemVariant of(Item item) {
		return of(item, DataComponentPatch.EMPTY);
	}

	public static ItemVariant of(Item item, DataComponentPatch components) {
		return item == Items.AIR ? BLANK : new ItemVariant(item, components);
	}

	public static ItemVariant of(ItemStack stack) {
		return stack.isEmpty() ? BLANK : of(stack.getItem(), stack.getComponentsPatch());
	}

	public Item getItem() {
		return item;
	}

	public boolean isBlank() {
		return item == Items.AIR;
	}

	public boolean isOf(Item other) {
		return item == other;
	}

	public boolean matches(ItemStack stack) {
		return stack.is(item) && stack.getComponentsPatch().equals(components);
	}

	public ItemStack toStack(int count) {
		if (isBlank()) {
			return ItemStack.EMPTY;
		}
		ItemStack stack = new ItemStack(item, count);
		stack.applyComponents(components);
		return stack;
	}
}
