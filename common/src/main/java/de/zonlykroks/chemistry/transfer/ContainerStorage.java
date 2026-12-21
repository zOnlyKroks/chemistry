package de.zonlykroks.chemistry.transfer;

import java.util.List;
import java.util.stream.IntStream;

import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;

public final class ContainerStorage extends CombinedStorage<ItemVariant, SingleSlotStorage<ItemVariant>> {
	private final List<SingleSlotStorage<ItemVariant>> slots;

	private ContainerStorage(List<SingleSlotStorage<ItemVariant>> slots) {
		super(slots);
		this.slots = slots;
	}

	public static ContainerStorage of(SimpleContainer container) {
		return new ContainerStorage(IntStream.range(0, container.getContainerSize())
			.<SingleSlotStorage<ItemVariant>>mapToObj(index -> new ContainerSlot(container, index))
			.toList());
	}

	public SingleSlotStorage<ItemVariant> getSlot(int index) {
		return slots.get(index);
	}

	@Override
	public long insert(ItemVariant resource, long maxAmount, TransactionContext transaction) {
		long inserted = 0;
		for (SingleSlotStorage<ItemVariant> slot : slots) {
			if (!slot.isResourceBlank()) {
				inserted += slot.insert(resource, maxAmount - inserted, transaction);
			}
		}
		return inserted + super.insert(resource, maxAmount - inserted, transaction);
	}

	private static final class ContainerSlot extends SnapshotParticipant<ItemStack> implements SingleSlotStorage<ItemVariant> {
		private final SimpleContainer container;
		private final int index;

		private ContainerSlot(SimpleContainer container, int index) {
			this.container = container;
			this.index = index;
		}

		private ItemStack stack() {
			return container.getItem(index);
		}

		// setItem would mark it changed even if the transaction gets rolled back
		private void setStack(ItemStack stack) {
			container.getItems().set(index, stack);
		}

		@Override
		public long insert(ItemVariant resource, long maxAmount, TransactionContext transaction) {
			ItemStack current = stack();
			if (resource.isBlank() || !(current.isEmpty() || resource.matches(current))) {
				return 0;
			}
			ItemStack offered = resource.toStack(1);
			if (!container.canPlaceItem(index, offered)) {
				return 0;
			}
			int inserted = (int) Math.min(maxAmount, container.getMaxStackSize(offered) - current.getCount());
			if (inserted <= 0) {
				return 0;
			}
			updateSnapshots(transaction);
			setStack(current.isEmpty() ? resource.toStack(inserted) : current.copyWithCount(current.getCount() + inserted));
			return inserted;
		}

		@Override
		public long extract(ItemVariant resource, long maxAmount, TransactionContext transaction) {
			ItemStack current = stack();
			if (current.isEmpty() || !resource.matches(current)) {
				return 0;
			}
			int extracted = (int) Math.min(maxAmount, current.getCount());
			if (extracted <= 0) {
				return 0;
			}
			updateSnapshots(transaction);
			setStack(extracted == current.getCount() ? ItemStack.EMPTY : current.copyWithCount(current.getCount() - extracted));
			return extracted;
		}

		@Override
		public boolean accepts(ItemVariant resource) {
			return container.canPlaceItem(index, resource.toStack(1));
		}

		@Override
		public ItemVariant getResource() {
			return ItemVariant.of(stack());
		}

		@Override
		public boolean isResourceBlank() {
			return stack().isEmpty();
		}

		@Override
		public long getAmount() {
			return stack().getCount();
		}

		@Override
		public long getCapacity() {
			return stack().isEmpty() ? container.getMaxStackSize() : container.getMaxStackSize(stack());
		}

		@Override
		protected ItemStack createSnapshot() {
			return stack();
		}

		@Override
		protected void readSnapshot(ItemStack snapshot) {
			setStack(snapshot);
		}

		@Override
		protected void onFinalCommit() {
			container.setChanged();
		}
	}
}
