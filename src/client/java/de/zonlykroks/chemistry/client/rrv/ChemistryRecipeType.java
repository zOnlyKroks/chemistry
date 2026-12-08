package de.zonlykroks.chemistry.client.rrv;

import de.zonlykroks.chemistry.Chemistry;

import java.util.Arrays;
import java.util.List;

import cc.cassian.rrv.api.recipe.ReliableClientRecipeType;

import org.jspecify.annotations.Nullable;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

/**
 * A recipe category. It has no background texture: the recipes draw their own arrow and slot backgrounds.
 */
final class ChemistryRecipeType implements ReliableClientRecipeType {
	private final Identifier id;
	private final Component title;
	private final int width;
	private final int height;
	private final List<ItemLike> workstations;

	ChemistryRecipeType(String path, String title, int width, int height, ItemLike... workstations) {
		this.id = Chemistry.id(path);
		this.title = Component.literal(title);
		this.width = width;
		this.height = height;
		this.workstations = Arrays.asList(workstations);
	}

	@Override
	public Component getDisplayName() {
		return title;
	}

	@Override
	public int getDisplayWidth() {
		return width;
	}

	@Override
	public int getDisplayHeight() {
		return height;
	}

	@Override
	public @Nullable Identifier getGuiTexture() {
		return null;
	}

	@Override
	public Identifier getId() {
		return id;
	}

	@Override
	public ItemStack getIcon() {
		return new ItemStack(workstations.getFirst());
	}

	@Override
	public List<ItemStack> getCraftReferences() {
		return workstations.stream().map(ItemStack::new).toList();
	}
}
