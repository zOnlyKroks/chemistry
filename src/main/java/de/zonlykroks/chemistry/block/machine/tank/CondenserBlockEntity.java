package de.zonlykroks.chemistry.block.machine.tank;

import de.zonlykroks.chemistry.chem.ChemistryData;
import de.zonlykroks.chemistry.chem.Element;
import de.zonlykroks.chemistry.chem.Isotope;
import de.zonlykroks.chemistry.chem.MatterState;
import de.zonlykroks.chemistry.config.ChemistryConfig;
import de.zonlykroks.chemistry.fluid.Tanks;
import de.zonlykroks.chemistry.menu.machine.CondenserMenu;
import de.zonlykroks.chemistry.registry.ChemistryRegistry;
import de.zonlykroks.chemistry.registry.MaterialForm;
import de.zonlykroks.chemistry.registry.MaterialRegistry;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.fluid.base.SingleFluidStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ContainerStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;

public class CondenserBlockEntity extends SingleTankBlockEntity {
	public static final int DATA_PROGRESS = DATA_FIRST_FREE;
	public static final int DATA_COUNT = DATA_PROGRESS + 1;

	private static final long TANK_CAPACITY = 16 * FluidConstants.BUCKET;
	private static final long POWER_PER_TICK = 8;

	private static Map<Fluid, Item> recipes;

	private final SimpleContainer items = container(1, (slot, stack) -> false);
	private final ContainerStorage itemStorage = ContainerStorage.of(items, null);
	private final InputTank tank = new InputTank(this::setChanged);
	private int progress;

	public CondenserBlockEntity(BlockPos pos, BlockState state) {
		super(ChemistryRegistry.get().machines().condenser().type(), pos, state, DATA_COUNT);
		energy(20_000, 1_000, 0);
	}

	public static synchronized Map<Fluid, Item> recipes() {
		if (recipes == null) {
			recipes = build();
		}
		return recipes;
	}

	private static Map<Fluid, Item> build() {
		MaterialRegistry materials = ChemistryRegistry.get().materials();
		Map<Fluid, Item> built = new HashMap<>();
		for (Element element : ChemistryData.get().elements()) {
			if (element.metal() && element.state() == MatterState.LIQUID && materials.fluids().containsKey(element.id())) {
				built.put(materials.fluids().get(element.id()).fluid(), materials.items(MaterialForm.INGOT).get(element.id()));
			}
		}
		for (Isotope isotope : ChemistryData.get().isotopes()) {
			if (isotope.metal() && isotope.state() == MatterState.LIQUID && materials.fluids().containsKey(isotope.id())) {
				built.put(materials.fluids().get(isotope.id()).fluid(), materials.items(MaterialForm.DUST).get(isotope.id()));
			}
		}
		return built;
	}

	@Override
	protected SingleFluidStorage tank() {
		return tank;
	}

	@Override
	protected int extraData(int id) {
		return id == DATA_PROGRESS ? progress : 0;
	}

	@Override
	public void serverTick(Level level, BlockPos pos, BlockState state) {
		int previous = progress;
		Item result = tank.getAmount() >= FluidConstants.BUCKET ? recipes().get(tank.getResource().getFluid()) : null;
		if (result == null || !hasRoomFor(result)) {
			progress = 0;
		} else if (drawEnergy(POWER_PER_TICK) && ++progress >= ChemistryConfig.get().machines.condenserTicks) {
			Tanks.drain(tank, FluidConstants.BUCKET);
			ItemStack output = items.getItem(0);
			if (output.isEmpty()) {
				items.setItem(0, new ItemStack(result));
			} else {
				output.grow(1);
			}
			items.setChanged();
			progress = 0;
		}
		if (progress != previous) {
			setChanged();
		}
	}

	private boolean hasRoomFor(Item result) {
		ItemStack output = items.getItem(0);
		return output.isEmpty() || (output.is(result) && output.getCount() < output.getMaxStackSize());
	}

	@Override
	public @Nullable Storage<ItemVariant> getItemStorage(@Nullable Direction side) {
		return itemStorage;
	}

	@Override
	public AbstractContainerMenu createMenu(int containerId, @NonNull Inventory inventory, @NonNull Player player) {
		return new CondenserMenu(containerId, inventory, items, data(), List.of(tank));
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

	private static final class InputTank extends SingleFluidStorage {
		private final Runnable onChange;

		private InputTank(Runnable onChange) {
			this.onChange = onChange;
		}

		@Override
		protected long getCapacity(FluidVariant variant) {
			return TANK_CAPACITY;
		}

		@Override
		protected boolean canInsert(FluidVariant variant) {
			return recipes().containsKey(variant.getFluid());
		}

		@Override
		protected boolean canExtract(FluidVariant variant) {
			return false;
		}

		@Override
		protected void onFinalCommit() {
			onChange.run();
		}
	}
}
