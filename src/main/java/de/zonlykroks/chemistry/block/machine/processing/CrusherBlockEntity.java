package de.zonlykroks.chemistry.block.machine.processing;

import de.zonlykroks.chemistry.config.ChemistryConfig;
import de.zonlykroks.chemistry.menu.machine.CrusherMenu;
import de.zonlykroks.chemistry.recipe.CrushingRecipes;
import de.zonlykroks.chemistry.registry.ChemistryRegistry;

import java.util.Optional;

import org.jspecify.annotations.NonNull;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

public class CrusherBlockEntity extends ItemProcessorBlockEntity {

	private static final long POWER_PER_TICK = 25;

	public CrusherBlockEntity(BlockPos pos, BlockState state) {
		super(ChemistryRegistry.get().machines().crusher().type(), pos, state);
		energy(20_000, 1_000, 0);
	}

	public static boolean accepts(int slot, ItemStack stack) {
		return slot == SLOT_INPUT && CrushingRecipes.find(stack).isPresent();
	}

	@Override
	protected Optional<CrushingRecipes.Entry> recipeFor(ItemStack stack) {
		return CrushingRecipes.find(stack);
	}

	@Override
	protected int processTicks() {
		return ChemistryConfig.get().machines.crusherTicks;
	}

	@Override
	protected long powerPerTick() {
		return POWER_PER_TICK;
	}

	@Override
	public AbstractContainerMenu createMenu(int containerId, @NonNull Inventory inventory, @NonNull Player player) {
		return new CrusherMenu(containerId, inventory, items(), data());
	}
}
