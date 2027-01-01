package de.zonlykroks.isotopia.multiblock;

import de.zonlykroks.isotopia.block.thermal.ThermalStorage;
import de.zonlykroks.isotopia.registry.IsotopiaRegistry;
import de.zonlykroks.kroklib.block.ServerTicking;
import de.zonlykroks.kroklib.transfer.EnergyStorage;
import de.zonlykroks.kroklib.transfer.FluidVariant;
import de.zonlykroks.kroklib.transfer.ItemVariant;
import de.zonlykroks.kroklib.transfer.Storage;
import de.zonlykroks.kroklib.transfer.TransferPlatform;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class ReactorPortBlockEntity extends BlockEntity implements ServerTicking {
	private @Nullable BlockPos controller;
	private @Nullable NuclearReactorBlockEntity lastReactor;
	private int lastRoles;

	public ReactorPortBlockEntity(BlockPos pos, BlockState state) {
		super(IsotopiaRegistry.get().machines().reactorPortType(), pos, state);
	}

	public void link(BlockPos controllerPos) {
		if (!controllerPos.equals(controller)) {
			controller = controllerPos.immutable();
			setChanged();
		}
	}

	private @Nullable NuclearReactorBlockEntity reactor() {
		if (level == null || controller == null) {
			return null;
		}
		if (level.getBlockEntity(controller) instanceof NuclearReactorBlockEntity reactor && reactor.isAssembled()) {
			return reactor;
		}
		return null;
	}

	public @Nullable Storage<FluidVariant> fluidStorage() {
		NuclearReactorBlockEntity reactor = reactor();
		return reactor == null ? null : reactor.getFluidStorage(null);
	}

	public @Nullable Storage<ItemVariant> itemStorage() {
		NuclearReactorBlockEntity reactor = reactor();
		return reactor == null ? null : reactor.getItemStorage(null);
	}

	public @Nullable EnergyStorage energyStorage() {
		NuclearReactorBlockEntity reactor = reactor();
		return reactor == null ? null : reactor.energyStorage();
	}

	public @Nullable ThermalStorage thermal() {
		NuclearReactorBlockEntity reactor = reactor();
		return reactor == null ? null : reactor.thermal();
	}

	@Override
	public void serverTick(Level tickLevel, BlockPos pos, BlockState state) {
		NuclearReactorBlockEntity reactor = reactor();
		int roles = reactor == null ? 0 : reactor.outputRoles();
		if (reactor != lastReactor || roles != lastRoles) {
			lastReactor = reactor;
			lastRoles = roles;
			TransferPlatform.get().storagesChanged(tickLevel, pos);
		}
	}

	@Override
	protected void saveAdditional(@NonNull ValueOutput output) {
		super.saveAdditional(output);
		if (controller != null) {
			output.putInt("controller_x", controller.getX());
			output.putInt("controller_y", controller.getY());
			output.putInt("controller_z", controller.getZ());
		}
	}

	@Override
	protected void loadAdditional(@NonNull ValueInput input) {
		super.loadAdditional(input);
		if (input.getInt("controller_x").isPresent()) {
			controller = new BlockPos(input.getIntOr("controller_x", 0), input.getIntOr("controller_y", 0), input.getIntOr("controller_z", 0));
		}
	}
}
