package de.zonlykroks.chemistry.platform;

import de.zonlykroks.chemistry.transfer.EnergyStorage;
import de.zonlykroks.chemistry.transfer.FluidVariant;
import de.zonlykroks.chemistry.transfer.ItemVariant;
import de.zonlykroks.chemistry.transfer.Storage;
import de.zonlykroks.chemistry.transfer.Transaction;
import de.zonlykroks.chemistry.transfer.TransactionContext;

import java.nio.file.Path;
import java.util.ServiceLoader;
import java.util.function.Consumer;
import java.util.function.Supplier;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.Level;

public interface Platform {
	static Platform get() {
		return Holder.INSTANCE;
	}

	final class Holder {
		private static final Platform INSTANCE = ServiceLoader.load(Platform.class, Platform.class.getClassLoader())
			.findFirst()
			.orElseThrow(() -> new IllegalStateException("No chemistry platform for this mod loader"));

		private Holder() {
		}
	}

	Path configDirectory();

	Transaction openTransaction();

	<T> Consumer<TransactionContext> createJournal(Supplier<T> save, Consumer<T> restore, Runnable onFinalCommit);

	@Nullable Storage<FluidVariant> findFluidStorage(Level level, BlockPos pos, Direction side);

	@Nullable Storage<ItemVariant> findItemStorage(Level level, BlockPos pos, Direction side);

	@Nullable EnergyStorage findEnergyStorage(Level level, BlockPos pos, Direction side);

	void storagesChanged(Level level, BlockPos pos);

	boolean interactWithFluidStorage(Storage<FluidVariant> storage, Player player, InteractionHand hand);

	@Nullable Storage<FluidVariant> fluidStorageOnCursor(Player player, AbstractContainerMenu menu);

	void addFluidAlias(Identifier from, Identifier to);
}
