package de.zonlykroks.chemistry.fabric;

import de.zonlykroks.chemistry.transfer.BlockLookup;
import de.zonlykroks.chemistry.transfer.EnergyStorage;
import de.zonlykroks.chemistry.transfer.FluidVariant;
import de.zonlykroks.chemistry.transfer.ItemVariant;
import de.zonlykroks.chemistry.transfer.SingleSlotStorage;
import de.zonlykroks.chemistry.transfer.Storage;
import de.zonlykroks.chemistry.transfer.Transaction;
import de.zonlykroks.chemistry.transfer.TransactionContext;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.function.Function;

import org.jspecify.annotations.Nullable;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;

final class FabricTransfer {
	static final Conversion<FluidVariant, net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant> FLUID = new Conversion<>(
		ours -> ours.isBlank()
			? net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant.blank()
			: net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant.of(ours.fluid(), ours.components()),
		theirs -> FluidVariant.of(theirs.getFluid(), theirs.getComponentsPatch()));
	static final Conversion<ItemVariant, net.fabricmc.fabric.api.transfer.v1.item.ItemVariant> ITEM = new Conversion<>(
		ours -> ours.isBlank()
			? net.fabricmc.fabric.api.transfer.v1.item.ItemVariant.blank()
			: net.fabricmc.fabric.api.transfer.v1.item.ItemVariant.of(ours.item(), ours.components()),
		theirs -> ItemVariant.of(theirs.getItem(), theirs.getComponentsPatch()));

	private FabricTransfer() {
	}

	record Conversion<O, F>(Function<O, F> toFabric, Function<F, O> fromFabric) {
	}

	static void exposeStorages() {
		BlockLookup.FLUID.providers().forEach((type, provider) -> FluidStorage.SIDED.registerForBlockEntity(
			(entity, side) -> expose(provider.apply(entity, side), FLUID), type));
		BlockLookup.ITEM.providers().forEach((type, provider) -> ItemStorage.SIDED.registerForBlockEntity(
			(entity, side) -> expose(provider.apply(entity, side), ITEM), type));
		BlockLookup.ENERGY.providers().forEach((type, provider) -> team.reborn.energy.api.EnergyStorage.SIDED.registerForBlockEntity(
			(entity, side) -> expose(provider.apply(entity, side)), type));
	}

	static <O, F> net.fabricmc.fabric.api.transfer.v1.storage.@Nullable Storage<F> expose(@Nullable Storage<O> storage, Conversion<O, F> conversion) {
		return storage == null ? null : new ExposedStorage<>(storage, conversion);
	}

	static <O, F> @Nullable Storage<O> foreign(net.fabricmc.fabric.api.transfer.v1.storage.@Nullable Storage<F> storage, Conversion<O, F> conversion) {
		return storage == null ? null : new ForeignStorage<>(storage, conversion);
	}

	static team.reborn.energy.api.@Nullable EnergyStorage expose(@Nullable EnergyStorage storage) {
		return storage == null ? null : new ExposedEnergy(storage);
	}

	static @Nullable EnergyStorage foreign(team.reborn.energy.api.@Nullable EnergyStorage storage) {
		return storage == null ? null : new ForeignEnergy(storage);
	}

	static net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext unwrap(TransactionContext transaction) {
		return ((Context) transaction).handle();
	}

	private interface Context extends TransactionContext {
		net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext handle();

		@Override
		default Transaction openNested() {
			return new OpenTransaction(handle().openNested());
		}
	}

	private record OuterContext(net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext handle) implements Context {
	}

	record OpenTransaction(net.fabricmc.fabric.api.transfer.v1.transaction.Transaction handle) implements Context, Transaction {
		@Override
		public Transaction openNested() {
			return Context.super.openNested();
		}

		@Override
		public void commit() {
			handle.commit();
		}

		@Override
		public void close() {
			handle.close();
		}
	}

	private record ExposedStorage<O, F>(Storage<O> storage, Conversion<O, F> conversion) implements net.fabricmc.fabric.api.transfer.v1.storage.Storage<F> {
		@Override
		public long insert(F resource, long maxAmount, net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext transaction) {
			return storage.insert(conversion.fromFabric().apply(resource), maxAmount, new OuterContext(transaction));
		}

		@Override
		public long extract(F resource, long maxAmount, net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext transaction) {
			return storage.extract(conversion.fromFabric().apply(resource), maxAmount, new OuterContext(transaction));
		}

		@Override
		public boolean supportsInsertion() {
			return storage.supportsInsertion();
		}

		@Override
		public boolean supportsExtraction() {
			return storage.supportsExtraction();
		}

		@Override
		public Iterator<StorageView<F>> iterator() {
			return storage.slots().stream().<StorageView<F>>map(slot -> new ExposedSlot<>(slot, conversion)).iterator();
		}
	}

	private record ExposedSlot<O, F>(SingleSlotStorage<O> slot, Conversion<O, F> conversion) implements StorageView<F> {
		@Override
		public long extract(F resource, long maxAmount, net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext transaction) {
			return slot.extract(conversion.fromFabric().apply(resource), maxAmount, new OuterContext(transaction));
		}

		@Override
		public boolean isResourceBlank() {
			return slot.isResourceBlank();
		}

		@Override
		public F getResource() {
			return conversion.toFabric().apply(slot.getResource());
		}

		@Override
		public long getAmount() {
			return slot.getAmount();
		}

		@Override
		public long getCapacity() {
			return slot.getCapacity();
		}
	}

	private record ForeignStorage<O, F>(net.fabricmc.fabric.api.transfer.v1.storage.Storage<F> storage, Conversion<O, F> conversion) implements Storage<O> {
		@Override
		public long insert(O resource, long maxAmount, TransactionContext transaction) {
			return storage.insert(conversion.toFabric().apply(resource), maxAmount, unwrap(transaction));
		}

		@Override
		public long extract(O resource, long maxAmount, TransactionContext transaction) {
			return storage.extract(conversion.toFabric().apply(resource), maxAmount, unwrap(transaction));
		}

		@Override
		public boolean supportsInsertion() {
			return storage.supportsInsertion();
		}

		@Override
		public boolean supportsExtraction() {
			return storage.supportsExtraction();
		}

		@Override
		public List<SingleSlotStorage<O>> slots() {
			List<SingleSlotStorage<O>> slots = new ArrayList<>();
			for (StorageView<F> view : storage) {
				slots.add(new ForeignSlot<>(view, storage.supportsExtraction(), conversion));
			}
			return slots;
		}
	}

	private record ForeignSlot<O, F>(StorageView<F> view, boolean supportsExtraction, Conversion<O, F> conversion) implements SingleSlotStorage<O> {
		@Override
		public long insert(O resource, long maxAmount, TransactionContext transaction) {
			return 0;
		}

		@Override
		public long extract(O resource, long maxAmount, TransactionContext transaction) {
			return view.extract(conversion.toFabric().apply(resource), maxAmount, unwrap(transaction));
		}

		@Override
		public boolean supportsInsertion() {
			return false;
		}

		@Override
		public O getResource() {
			return conversion.fromFabric().apply(view.getResource());
		}

		@Override
		public boolean isResourceBlank() {
			return view.isResourceBlank();
		}

		@Override
		public long getAmount() {
			return view.getAmount();
		}

		@Override
		public long getCapacity() {
			return view.getCapacity();
		}
	}

	private record ExposedEnergy(EnergyStorage storage) implements team.reborn.energy.api.EnergyStorage {
		@Override
		public long insert(long maxAmount, net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext transaction) {
			return storage.insert(maxAmount, new OuterContext(transaction));
		}

		@Override
		public long extract(long maxAmount, net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext transaction) {
			return storage.extract(maxAmount, new OuterContext(transaction));
		}

		@Override
		public boolean supportsInsertion() {
			return storage.supportsInsertion();
		}

		@Override
		public boolean supportsExtraction() {
			return storage.supportsExtraction();
		}

		@Override
		public long getAmount() {
			return storage.getAmount();
		}

		@Override
		public long getCapacity() {
			return storage.getCapacity();
		}
	}

	private record ForeignEnergy(team.reborn.energy.api.EnergyStorage storage) implements EnergyStorage {
		@Override
		public long insert(long maxAmount, TransactionContext transaction) {
			return storage.insert(maxAmount, unwrap(transaction));
		}

		@Override
		public long extract(long maxAmount, TransactionContext transaction) {
			return storage.extract(maxAmount, unwrap(transaction));
		}

		@Override
		public boolean supportsInsertion() {
			return storage.supportsInsertion();
		}

		@Override
		public boolean supportsExtraction() {
			return storage.supportsExtraction();
		}

		@Override
		public long getAmount() {
			return storage.getAmount();
		}

		@Override
		public long getCapacity() {
			return storage.getCapacity();
		}
	}
}
