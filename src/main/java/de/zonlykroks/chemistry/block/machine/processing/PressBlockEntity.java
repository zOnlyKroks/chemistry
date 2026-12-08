package de.zonlykroks.chemistry.block.machine.processing;

import de.zonlykroks.chemistry.config.ChemistryConfig;
import de.zonlykroks.chemistry.menu.machine.PressMenu;
import de.zonlykroks.chemistry.recipe.PressingRecipes;
import de.zonlykroks.chemistry.registry.ChemistryRegistry;

import java.util.Optional;

import org.jspecify.annotations.NonNull;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

public class PressBlockEntity extends ItemProcessorBlockEntity {

	private static final long POWER_PER_TICK = 20;

	public PressBlockEntity(BlockPos pos, BlockState state) {
		super(ChemistryRegistry.get().machines().press().type(), pos, state);
		energy(20_000, 1_000, 0);
	}

	public static boolean accepts(int slot, ItemStack stack) {
		return slot == SLOT_INPUT && PressingRecipes.find(stack).isPresent();
	}

	@Override
	protected Optional<PressingRecipes.Entry> recipeFor(ItemStack stack) {
		return PressingRecipes.find(stack);
	}

	@Override
	protected int processTicks() {
		return ChemistryConfig.get().machines.pressTicks;
	}

	@Override
	protected long powerPerTick() {
		return POWER_PER_TICK;
	}

	@Override
	public AbstractContainerMenu createMenu(int containerId, @NonNull Inventory inventory, @NonNull Player player) {
		return new PressMenu(containerId, inventory, items(), data());
	}
}
