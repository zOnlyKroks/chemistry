package de.zonlykroks.isotopia.platform;

import de.zonlykroks.isotopia.transfer.EnergyStorage;
import de.zonlykroks.isotopia.transfer.FluidVariant;
import de.zonlykroks.isotopia.transfer.ItemVariant;
import de.zonlykroks.isotopia.transfer.Storage;
import de.zonlykroks.isotopia.transfer.Transaction;
import de.zonlykroks.isotopia.transfer.TransactionContext;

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
			.orElseThrow(() -> new IllegalStateException("No isotopia platform for this mod loader"));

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
