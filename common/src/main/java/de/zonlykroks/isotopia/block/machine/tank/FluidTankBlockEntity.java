package de.zonlykroks.isotopia.block.machine.tank;

import de.zonlykroks.isotopia.menu.machine.SingleTankMenu;
import de.zonlykroks.isotopia.registry.IsotopiaRegistry;
import de.zonlykroks.isotopia.transfer.FluidConstants;
import de.zonlykroks.isotopia.transfer.SingleFluidStorage;

import java.util.List;

import org.jspecify.annotations.NonNull;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.state.BlockState;

public class FluidTankBlockEntity extends SingleTankBlockEntity {
	public static final long CAPACITY_BUCKETS = 64;

	private final SingleFluidStorage tank = SingleFluidStorage.withFixedCapacity(CAPACITY_BUCKETS * FluidConstants.BUCKET, this::setChanged);

	public FluidTankBlockEntity(BlockPos pos, BlockState state) {
		super(IsotopiaRegistry.get().machines().fluidTank().type(), pos, state, DATA_FIRST_FREE);
	}

	@Override
	protected SingleFluidStorage tank() {
		return tank;
	}

	@Override
	public AbstractContainerMenu createMenu(int containerId, @NonNull Inventory inventory, @NonNull Player player) {
		return new SingleTankMenu(IsotopiaRegistry.get().machines().fluidTank().menu(), containerId, inventory, data(), List.of(tank));
	}
}
