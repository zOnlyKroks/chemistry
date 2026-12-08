package de.zonlykroks.chemistry.block.machine.tank;

import de.zonlykroks.chemistry.menu.machine.SingleTankMenu;
import de.zonlykroks.chemistry.registry.ChemistryRegistry;

import java.util.List;

import org.jspecify.annotations.NonNull;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.state.BlockState;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.base.SingleFluidStorage;

public class FluidTankBlockEntity extends SingleTankBlockEntity {
	public static final long CAPACITY_BUCKETS = 64;

	private final SingleFluidStorage tank = SingleFluidStorage.withFixedCapacity(CAPACITY_BUCKETS * FluidConstants.BUCKET, this::setChanged);

	public FluidTankBlockEntity(BlockPos pos, BlockState state) {
		super(ChemistryRegistry.get().machines().fluidTank().type(), pos, state, DATA_FIRST_FREE);
	}

	@Override
	protected SingleFluidStorage tank() {
		return tank;
	}

	@Override
	public AbstractContainerMenu createMenu(int containerId, @NonNull Inventory inventory, @NonNull Player player) {
		return new SingleTankMenu(ChemistryRegistry.get().machines().fluidTank().menu(), containerId, inventory, data(), List.of(tank));
	}
}
