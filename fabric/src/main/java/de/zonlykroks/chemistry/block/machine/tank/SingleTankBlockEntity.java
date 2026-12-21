package de.zonlykroks.chemistry.block.machine.tank;

import de.zonlykroks.chemistry.block.MachineBlockEntity;
import de.zonlykroks.chemistry.fluid.Tanks;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorageUtil;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.fluid.base.SingleFluidStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SidedStorageBlockEntity;

public abstract class SingleTankBlockEntity extends MachineBlockEntity implements SidedStorageBlockEntity {
	public static final int DATA_FLUID = 1;
	public static final int DATA_AMOUNT = 2;
	public static final int DATA_FIRST_FREE = 3;

	private final ContainerData data;

	protected SingleTankBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, int dataCount) {
		super(type, pos, state);
		data = syncData(dataCount, this::dataValue);
	}

	protected abstract SingleFluidStorage tank();

	protected int extraData(int id) {
		return 0;
	}

	protected ContainerData data() {
		return data;
	}

	private int dataValue(int id) {
		return switch (id) {
			case DATA_FLUID -> Tanks.rawFluidId(tank());
			case DATA_AMOUNT -> Tanks.milliBuckets(tank());
			default -> extraData(id);
		};
	}

	@Override
	public boolean interact(ItemStack stack, Player player, InteractionHand hand) {
		return FluidStorageUtil.interactWithFluidStorage(tank(), player, hand);
	}

	@Override
	public @Nullable Storage<FluidVariant> getFluidStorage(@Nullable Direction side) {
		return tank();
	}

	@Override
	protected void saveAdditional(@NonNull ValueOutput output) {
		super.saveAdditional(output);
		tank().writeValue(output.child("tank"));
	}

	@Override
	protected void loadAdditional(@NonNull ValueInput input) {
		super.loadAdditional(input);
		tank().readValue(input.childOrEmpty("tank"));
	}
}
