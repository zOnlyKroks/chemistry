package de.zonlykroks.chemistry.fabric;

import de.zonlykroks.chemistry.platform.Platform;
import de.zonlykroks.chemistry.transfer.EnergyStorage;
import de.zonlykroks.chemistry.transfer.FluidVariant;
import de.zonlykroks.chemistry.transfer.ItemVariant;
import de.zonlykroks.chemistry.transfer.Storage;
import de.zonlykroks.chemistry.transfer.Transaction;
import de.zonlykroks.chemistry.transfer.TransactionContext;

import java.nio.file.Path;
import java.util.function.Consumer;
import java.util.function.Supplier;

import org.jspecify.annotations.Nullable;

import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorageUtil;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.fabricmc.fabric.api.transfer.v1.transaction.base.SnapshotParticipant;
import net.fabricmc.loader.api.FabricLoader;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.Level;

public final class FabricPlatform implements Platform {
	@Override
	public Path configDirectory() {
		return FabricLoader.getInstance().getConfigDir();
	}

	@Override
	public Transaction openTransaction() {
		return new FabricTransfer.OpenTransaction(net.fabricmc.fabric.api.transfer.v1.transaction.Transaction.openOuter());
	}

	@Override
	public <T> Consumer<TransactionContext> createJournal(Supplier<T> save, Consumer<T> restore, Runnable onFinalCommit) {
		SnapshotParticipant<T> participant = new SnapshotParticipant<>() {
			@Override
			protected T createSnapshot() {
				return save.get();
			}

			@Override
			protected void readSnapshot(T snapshot) {
				restore.accept(snapshot);
			}

			@Override
			protected void onFinalCommit() {
				onFinalCommit.run();
			}
		};
		return transaction -> participant.updateSnapshots(FabricTransfer.unwrap(transaction));
	}

	@Override
	public @Nullable Storage<FluidVariant> findFluidStorage(Level level, BlockPos pos, Direction side) {
		return FabricTransfer.foreign(FluidStorage.SIDED.find(level, pos, side), FabricTransfer.FLUID);
	}

	@Override
	public @Nullable Storage<ItemVariant> findItemStorage(Level level, BlockPos pos, Direction side) {
		return FabricTransfer.foreign(ItemStorage.SIDED.find(level, pos, side), FabricTransfer.ITEM);
	}

	@Override
	public @Nullable EnergyStorage findEnergyStorage(Level level, BlockPos pos, Direction side) {
		return FabricTransfer.foreign(team.reborn.energy.api.EnergyStorage.SIDED.find(level, pos, side));
	}

	@Override
	public void storagesChanged(Level level, BlockPos pos) {
	}

	@Override
	public boolean interactWithFluidStorage(Storage<FluidVariant> storage, Player player, InteractionHand hand) {
		return FluidStorageUtil.interactWithFluidStorage(FabricTransfer.expose(storage, FabricTransfer.FLUID), player, hand);
	}

	@Override
	public @Nullable Storage<FluidVariant> fluidStorageOnCursor(Player player, AbstractContainerMenu menu) {
		return FabricTransfer.foreign(ContainerItemContext.ofPlayerCursor(player, menu).find(FluidStorage.ITEM), FabricTransfer.FLUID);
	}

	@Override
	public void addFluidAlias(Identifier from, Identifier to) {
		BuiltInRegistries.FLUID.addAlias(from, to);
	}
}
