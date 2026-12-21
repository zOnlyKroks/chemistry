package de.zonlykroks.chemistry.neoforge;

import de.zonlykroks.chemistry.transfer.BlockLookup;
import de.zonlykroks.chemistry.transfer.EnergyStorage;
import de.zonlykroks.chemistry.transfer.FluidConstants;
import de.zonlykroks.chemistry.transfer.FluidVariant;
import de.zonlykroks.chemistry.transfer.ItemVariant;
import de.zonlykroks.chemistry.transfer.SingleSlotStorage;
import de.zonlykroks.chemistry.transfer.Storage;
import de.zonlykroks.chemistry.transfer.Transaction;
import de.zonlykroks.chemistry.transfer.TransactionContext;

import com.google.common.primitives.Ints;

import java.util.List;
import java.util.function.Function;
import java.util.function.ToLongFunction;
import java.util.stream.IntStream;

import org.jspecify.annotations.Nullable;

import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.resource.Resource;

final class NeoForgeTransfer {
	static final Conversion<FluidVariant, FluidResource> FLUID = new Conversion<>(
		ours -> ours.isBlank() ? FluidResource.EMPTY : FluidResource.of(ours.fluid(), ours.components()),
		theirs -> theirs.isEmpty() ? FluidVariant.blank() : FluidVariant.of(theirs.getFluid(), theirs.getComponentsPatch()),
		FluidResource.EMPTY, FluidConstants.MILLIBUCKET);
	static final Conversion<ItemVariant, ItemResource> ITEM = new Conversion<>(
		ours -> ours.isBlank() ? ItemResource.EMPTY : ItemResource.of(ours.item(), ours.components()),
		theirs -> theirs.isEmpty() ? ItemVariant.blank() : ItemVariant.of(theirs.getItem(), theirs.getComponentsPatch()),
		ItemResource.EMPTY, 1);

	private NeoForgeTransfer() {
	}

	record Conversion<O, N extends Resource>(Function<O, N> toNeoForge, Function<N, O> fromNeoForge, N empty, long unit) {
	}

	static void exposeStorages(RegisterCapabilitiesEvent event) {
		BlockLookup.FLUID.providers().forEach((type, provider) -> event.registerBlockEntity(Capabilities.Fluid.BLOCK, type,
			(entity, side) -> expose(provider.apply(entity, side), FLUID)));
		BlockLookup.ITEM.providers().forEach((type, provider) -> event.registerBlockEntity(Capabilities.Item.BLOCK, type,
			(entity, side) -> expose(provider.apply(entity, side), ITEM)));
		BlockLookup.ENERGY.providers().forEach((type, provider) -> event.registerBlockEntity(Capabilities.Energy.BLOCK, type,
			(entity, side) -> expose(provider.apply(entity, side))));
	}

	static <O, N extends Resource> @Nullable ResourceHandler<N> expose(@Nullable Storage<O> storage, Conversion<O, N> conversion) {
		return storage == null ? null : new ExposedHandler<>(storage, storage.slots(), conversion);
	}

	static <O, N extends Resource> @Nullable Storage<O> foreign(@Nullable ResourceHandler<N> handler, Conversion<O, N> conversion) {
		return handler == null ? null : new ForeignStorage<>(handler, conversion);
	}

	static @Nullable EnergyHandler expose(@Nullable EnergyStorage storage) {
		return storage == null ? null : new ExposedEnergy(storage);
	}

	static @Nullable EnergyStorage foreign(@Nullable EnergyHandler handler) {
		return handler == null ? null : new ForeignEnergy(handler);
	}

	static net.neoforged.neoforge.transfer.transaction.TransactionContext unwrap(TransactionContext transaction) {
		return ((Context) transaction).handle();
	}

	private interface Context extends TransactionContext {
		net.neoforged.neoforge.transfer.transaction.TransactionContext handle();

		@Override
		default Transaction openNested() {
			return new OpenTransaction(net.neoforged.neoforge.transfer.transaction.Transaction.open(handle()));
		}
	}

	private record OuterContext(net.neoforged.neoforge.transfer.transaction.TransactionContext handle) implements Context {
	}

	record OpenTransaction(net.neoforged.neoforge.transfer.transaction.Transaction handle) implements Context, Transaction {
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

	@FunctionalInterface
	private interface Move {
		long move(long amount, TransactionContext transaction);
	}

	private static int moveWhole(int amount, long unit, net.neoforged.neoforge.transfer.transaction.TransactionContext context, Move move) {
		if (amount <= 0) {
			return 0;
		}
		TransactionContext transaction = new OuterContext(context);
		if (unit == 1) {
			return (int) move.move(amount, transaction);
		}
		long possible;
		try (Transaction probe = transaction.openNested()) {
			possible = move.move(amount * unit, probe) / unit;
		}
		if (possible > 0) {
			try (Transaction nested = transaction.openNested()) {
				if (move.move(possible * unit, nested) == possible * unit) {
					nested.commit();
					return (int) possible;
				}
			}
		}
		return 0;
	}

	private record ExposedHandler<O, N extends Resource>(
		Storage<O> storage, List<? extends SingleSlotStorage<O>> slots, Conversion<O, N> conversion
	) implements ResourceHandler<N> {
		@Override
		public int size() {
			return slots.size();
		}

		@Override
		public N getResource(int index) {
			SingleSlotStorage<O> slot = slots.get(index);
			return slot.getAmount() < conversion.unit() ? conversion.empty() : conversion.toNeoForge().apply(slot.getResource());
		}

		@Override
		public long getAmountAsLong(int index) {
			return slots.get(index).getAmount() / conversion.unit();
		}

		@Override
		public long getCapacityAsLong(int index, N resource) {
			return resource.isEmpty() || isValid(index, resource) ? slots.get(index).getCapacity() / conversion.unit() : 0;
		}

		@Override
		public boolean isValid(int index, N resource) {
			return slots.get(index).accepts(conversion.fromNeoForge().apply(resource));
		}

		@Override
		public int insert(int index, N resource, int amount, net.neoforged.neoforge.transfer.transaction.TransactionContext transaction) {
			return insertInto(slots.get(index), resource, amount, transaction);
		}

		@Override
		public int insert(N resource, int amount, net.neoforged.neoforge.transfer.transaction.TransactionContext transaction) {
			return insertInto(storage, resource, amount, transaction);
		}

		@Override
		public int extract(int index, N resource, int amount, net.neoforged.neoforge.transfer.transaction.TransactionContext transaction) {
			return extractFrom(slots.get(index), resource, amount, transaction);
		}

		@Override
		public int extract(N resource, int amount, net.neoforged.neoforge.transfer.transaction.TransactionContext transaction) {
			return extractFrom(storage, resource, amount, transaction);
		}

		private int insertInto(Storage<O> target, N resource, int amount, net.neoforged.neoforge.transfer.transaction.TransactionContext context) {
			O ours = conversion.fromNeoForge().apply(resource);
			return moveWhole(amount, conversion.unit(), context, (max, transaction) -> target.insert(ours, max, transaction));
		}

		private int extractFrom(Storage<O> source, N resource, int amount, net.neoforged.neoforge.transfer.transaction.TransactionContext context) {
			O ours = conversion.fromNeoForge().apply(resource);
			return moveWhole(amount, conversion.unit(), context, (max, transaction) -> source.extract(ours, max, transaction));
		}
	}

	private record ForeignStorage<O, N extends Resource>(ResourceHandler<N> handler, Conversion<O, N> conversion) implements Storage<O> {
		@Override
		public long insert(O resource, long maxAmount, TransactionContext transaction) {
			int amount = Ints.saturatedCast(maxAmount / conversion.unit());
			return amount <= 0 ? 0 : handler.insert(conversion.toNeoForge().apply(resource), amount, unwrap(transaction)) * conversion.unit();
		}

		@Override
		public long extract(O resource, long maxAmount, TransactionContext transaction) {
			int amount = Ints.saturatedCast(maxAmount / conversion.unit());
			return amount <= 0 ? 0 : handler.extract(conversion.toNeoForge().apply(resource), amount, unwrap(transaction)) * conversion.unit();
		}

		@Override
		public List<SingleSlotStorage<O>> slots() {
			return IntStream.range(0, handler.size()).<SingleSlotStorage<O>>mapToObj(index -> new ForeignSlot<>(handler, index, conversion)).toList();
		}
	}

	private record ForeignSlot<O, N extends Resource>(ResourceHandler<N> handler, int index, Conversion<O, N> conversion) implements SingleSlotStorage<O> {
		@Override
		public long insert(O resource, long maxAmount, TransactionContext transaction) {
			int amount = Ints.saturatedCast(maxAmount / conversion.unit());
			return amount <= 0 ? 0 : handler.insert(index, conversion.toNeoForge().apply(resource), amount, unwrap(transaction)) * conversion.unit();
		}

		@Override
		public long extract(O resource, long maxAmount, TransactionContext transaction) {
			int amount = Ints.saturatedCast(maxAmount / conversion.unit());
			return amount <= 0 ? 0 : handler.extract(index, conversion.toNeoForge().apply(resource), amount, unwrap(transaction)) * conversion.unit();
		}

		@Override
		public boolean accepts(O resource) {
			return handler.isValid(index, conversion.toNeoForge().apply(resource));
		}

		@Override
		public O getResource() {
			return conversion.fromNeoForge().apply(handler.getResource(index));
		}

		@Override
		public boolean isResourceBlank() {
			return handler.getResource(index).isEmpty();
		}

		@Override
		public long getAmount() {
			return handler.getAmountAsLong(index) * conversion.unit();
		}

		@Override
		public long getCapacity() {
			return handler.getCapacityAsLong(index, handler.getResource(index)) * conversion.unit();
		}
	}

	private record ExposedEnergy(EnergyStorage storage) implements EnergyHandler {
		@Override
		public long getAmountAsLong() {
			return storage.getAmount();
		}

		@Override
		public long getCapacityAsLong() {
			return storage.getCapacity();
		}

		@Override
		public int insert(int amount, net.neoforged.neoforge.transfer.transaction.TransactionContext transaction) {
			return (int) storage.insert(amount, new OuterContext(transaction));
		}

		@Override
		public int extract(int amount, net.neoforged.neoforge.transfer.transaction.TransactionContext transaction) {
			return (int) storage.extract(amount, new OuterContext(transaction));
		}
	}

	private record ForeignEnergy(EnergyHandler handler) implements EnergyStorage {
		@Override
		public long insert(long maxAmount, TransactionContext transaction) {
			return handler.insert(Ints.saturatedCast(maxAmount), unwrap(transaction));
		}

		@Override
		public long extract(long maxAmount, TransactionContext transaction) {
			return handler.extract(Ints.saturatedCast(maxAmount), unwrap(transaction));
		}

		// no way to ask a NeoForge handler, so try it
		@Override
		public boolean supportsInsertion() {
			return wouldMove(transaction -> insert(Integer.MAX_VALUE, transaction));
		}

		@Override
		public boolean supportsExtraction() {
			return wouldMove(transaction -> extract(Integer.MAX_VALUE, transaction));
		}

		private static boolean wouldMove(ToLongFunction<TransactionContext> attempt) {
			var current = net.neoforged.neoforge.transfer.transaction.Transaction.getCurrentOpenedTransaction();
			try (var probe = new OpenTransaction(net.neoforged.neoforge.transfer.transaction.Transaction.open(current))) {
				return attempt.applyAsLong(probe) > 0;
			}
		}

		@Override
		public long getAmount() {
			return handler.getAmountAsLong();
		}

		@Override
		public long getCapacity() {
			return handler.getCapacityAsLong();
		}
	}
}
