package de.zonlykroks.chemistry.block.power;

import de.zonlykroks.chemistry.config.ChemistryConfig;
import de.zonlykroks.chemistry.block.MachineBlockEntity;
import de.zonlykroks.chemistry.menu.machine.BatteryMenu;
import de.zonlykroks.chemistry.registry.ChemistryRegistry;

import org.jspecify.annotations.NonNull;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.level.block.state.BlockState;

public class BatteryBlockEntity extends MachineBlockEntity {
	public static final long TRANSFER_PER_TICK = 2_000;

	private final ContainerData data = syncData(1, id -> 0);

	public BatteryBlockEntity(BlockPos pos, BlockState state) {
		super(ChemistryRegistry.get().machines().battery().type(), pos, state);
		energy(ChemistryConfig.get().power.batteryCapacity, TRANSFER_PER_TICK, TRANSFER_PER_TICK);
	}

	@Override
	public AbstractContainerMenu createMenu(int containerId, @NonNull Inventory inventory, @NonNull Player player) {
		return new BatteryMenu(containerId, inventory, data);
	}
}
