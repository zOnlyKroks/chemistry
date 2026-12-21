package de.zonlykroks.chemistry.block.conduit;

import de.zonlykroks.chemistry.registry.ChemistryRegistry;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.Containers;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import net.fabricmc.fabric.api.transfer.v1.item.ContainerStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageUtil;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;

public class ItemPipeBlockEntity extends StorageConduitBlockEntity<Storage<ItemVariant>> {
	private static final int RATE = 4;

	private final SimpleContainer container = new SimpleContainer(1) {
		@Override
		public void setChanged() {
			super.setChanged();
			ItemPipeBlockEntity.this.setChanged();
		}
	};
	private final ContainerStorage buffer = ContainerStorage.of(container, null);

	public ItemPipeBlockEntity(BlockPos pos, BlockState state) {
		super(ChemistryRegistry.get().machines().itemPipe().type(), pos, state);
	}

	@Override
	protected Storage<ItemVariant> buffer() {
		return buffer;
	}

	@Override
	protected Storage<ItemVariant> storageAt(Direction direction) {
		return ItemStorage.SIDED.find(level, worldPosition.relative(direction), direction.getOpposite());
	}

	@Override
	protected boolean accepts(Storage<ItemVariant> storage) {
		return storage.supportsInsertion();
	}

	@Override
	protected boolean gives(Storage<ItemVariant> storage) {
		return storage.supportsExtraction();
	}

	@Override
	protected void transfer(Storage<ItemVariant> from, Storage<ItemVariant> to) {
		move(from, to, RATE);
	}

	@Override
	protected void balanceWith(ConduitBlockEntity other) {
		ItemPipeBlockEntity pipe = (ItemPipeBlockEntity) other;
		ItemStack mine = container.getItem(0);
		ItemStack theirs = pipe.container.getItem(0);
		int difference = mine.getCount() - theirs.getCount();
		if (mine.isEmpty() || difference <= 0 || !(theirs.isEmpty() || ItemStack.isSameItemSameComponents(mine, theirs))) {
			return;
		}
		move(buffer, pipe.buffer, Math.min(RATE, Math.max(1, difference / 2)));
	}

	private static void move(Storage<ItemVariant> from, Storage<ItemVariant> to, long amount) {
		try (Transaction transaction = Transaction.openOuter()) {
			if (StorageUtil.move(from, to, variant -> true, amount, transaction) > 0) {
				transaction.commit();
			}
		}
	}

	@Override
	public void preRemoveSideEffects(BlockPos pos, BlockState state) {
		if (level != null) {
			Containers.dropContents(level, pos, container);
		}
	}

	@Override
	protected void saveBuffer(ValueOutput output) {
		container.storeAsItemList(output.list("items", ItemStack.CODEC));
	}

	@Override
	protected void loadBuffer(ValueInput input) {
		container.fromItemList(input.listOrEmpty("items", ItemStack.CODEC));
	}
}
