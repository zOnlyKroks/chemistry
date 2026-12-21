package de.zonlykroks.chemistry.neoforge;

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

import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.fluid.FluidUtil;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.Level;

public final class NeoForgePlatform implements Platform {
	@Override
	public Path configDirectory() {
		return FMLPaths.CONFIGDIR.get();
	}

	@Override
	public Transaction openTransaction() {
		return new NeoForgeTransfer.OpenTransaction(net.neoforged.neoforge.transfer.transaction.Transaction.openRoot());
	}

	@Override
	public <T> Consumer<TransactionContext> createJournal(Supplier<T> save, Consumer<T> restore, Runnable onFinalCommit) {
		SnapshotJournal<T> journal = new SnapshotJournal<>() {
			@Override
			protected T createSnapshot() {
				return save.get();
			}

			@Override
			protected void revertToSnapshot(T snapshot) {
				restore.accept(snapshot);
			}

			@Override
			protected void onRootCommit(T original) {
				onFinalCommit.run();
			}
		};
		return transaction -> journal.updateSnapshots(NeoForgeTransfer.unwrap(transaction));
	}

	@Override
	public @Nullable Storage<FluidVariant> findFluidStorage(Level level, BlockPos pos, Direction side) {
		return NeoForgeTransfer.foreign(level.getCapability(Capabilities.Fluid.BLOCK, pos, side), NeoForgeTransfer.FLUID);
	}

	@Override
	public @Nullable Storage<ItemVariant> findItemStorage(Level level, BlockPos pos, Direction side) {
		return NeoForgeTransfer.foreign(level.getCapability(Capabilities.Item.BLOCK, pos, side), NeoForgeTransfer.ITEM);
	}

	@Override
	public @Nullable EnergyStorage findEnergyStorage(Level level, BlockPos pos, Direction side) {
		return NeoForgeTransfer.foreign(level.getCapability(Capabilities.Energy.BLOCK, pos, side));
	}

	@Override
	public void storagesChanged(Level level, BlockPos pos) {
		level.invalidateCapabilities(pos);
	}

	@Override
	public boolean interactWithFluidStorage(Storage<FluidVariant> storage, Player player, InteractionHand hand) {
		return FluidUtil.interactWithFluidHandler(player, hand, null, NeoForgeTransfer.expose(storage, NeoForgeTransfer.FLUID), null);
	}

	@Override
	public @Nullable Storage<FluidVariant> fluidStorageOnCursor(Player player, AbstractContainerMenu menu) {
		return NeoForgeTransfer.foreign(
			ItemAccess.forPlayerCursor(player, menu).oneByOne().getCapability(Capabilities.Fluid.ITEM), NeoForgeTransfer.FLUID);
	}

	@Override
	public void addFluidAlias(Identifier from, Identifier to) {
		BuiltInRegistries.FLUID.addAlias(from, to);
	}
}
