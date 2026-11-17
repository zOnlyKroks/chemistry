package de.zonlykroks.chemistry.block.machine;

import de.zonlykroks.chemistry.block.MachineBlockEntity;
import de.zonlykroks.chemistry.menu.machine.CrusherMenu;
import de.zonlykroks.chemistry.registry.ChemistryRegistry;
import de.zonlykroks.chemistry.registry.CrushingRecipes;

import java.util.List;
import java.util.Optional;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import net.fabricmc.fabric.api.transfer.v1.item.ContainerStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.base.CombinedStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SidedStorageBlockEntity;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SingleSlotStorage;

public class CrusherBlockEntity extends MachineBlockEntity implements SidedStorageBlockEntity {
	public static final int SLOT_INPUT = 0;
	public static final int SLOT_OUTPUT = 1;
	public static final int DATA_PROGRESS = 1;
	public static final int DATA_COUNT = 2;
	public static final int CRUSH_TICKS = 100;

	private static final long POWER_PER_TICK = 25;

	private final SimpleContainer items = container(2, CrusherBlockEntity::accepts);
	private final ContainerStorage itemStorage = ContainerStorage.of(items, null);
	private final Storage<ItemVariant> topStorage = slot(SLOT_INPUT);
	private final Storage<ItemVariant> sideStorage = slot(SLOT_OUTPUT);
	private final ContainerData data = syncData(DATA_COUNT, this::dataValue);
	private int progress;

	public CrusherBlockEntity(BlockPos pos, BlockState state) {
		super(ChemistryRegistry.get().crusher().type(), pos, state);
		energy(20_000, 1_000, 0);
	}

	public static boolean accepts(int slot, ItemStack stack) {
		return slot == SLOT_INPUT && CrushingRecipes.find(stack).isPresent();
	}

	private Storage<ItemVariant> slot(int index) {
		return new CombinedStorage<ItemVariant, SingleSlotStorage<ItemVariant>>(List.of(itemStorage.getSlot(index)));
	}

	private int dataValue(int id) {
		return progress;
	}

	@Override
	public void serverTick(Level level, BlockPos pos, BlockState state) {
		int previous = progress;
		Optional<CrushingRecipes.Entry> recipe = CrushingRecipes.find(items.getItem(SLOT_INPUT));
		boolean canWork = recipe.isPresent() && hasRoomFor(recipe.get());

		if (!canWork) {
			progress = 0;
		} else if (drawEnergy(POWER_PER_TICK) && ++progress >= CRUSH_TICKS) {
			craft(recipe.get());
			progress = 0;
		}
		if (progress != previous) {
			setChanged();
		}
	}

	private boolean hasRoomFor(CrushingRecipes.Entry recipe) {
		ItemStack output = items.getItem(SLOT_OUTPUT);
		return output.isEmpty() || (output.is(recipe.output()) && output.getCount() + recipe.count() <= output.getMaxStackSize());
	}

	private void craft(CrushingRecipes.Entry recipe) {
		items.getItem(SLOT_INPUT).shrink(1);
		ItemStack output = items.getItem(SLOT_OUTPUT);
		if (output.isEmpty()) {
			items.setItem(SLOT_OUTPUT, new ItemStack(recipe.output(), recipe.count()));
		} else {
			output.grow(recipe.count());
		}
		items.setChanged();
	}

	@Override
	public @Nullable Storage<ItemVariant> getItemStorage(@Nullable Direction side) {
		if (side == null) {
			return itemStorage;
		}
		return side == Direction.UP ? topStorage : sideStorage;
	}

	@Override
	public AbstractContainerMenu createMenu(int containerId, @NonNull Inventory inventory, @NonNull Player player) {
		return new CrusherMenu(containerId, inventory, items, data);
	}

	@Override
	protected void saveAdditional(@NonNull ValueOutput output) {
		super.saveAdditional(output);
		output.putInt("progress", progress);
	}

	@Override
	protected void loadAdditional(@NonNull ValueInput input) {
		super.loadAdditional(input);
		progress = input.getIntOr("progress", 0);
	}
}
