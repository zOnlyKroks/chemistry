package de.zonlykroks.chemistry.block.conduit;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public abstract class StorageConduitBlockEntity<S> extends ConduitBlockEntity {
	protected StorageConduitBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}

	protected abstract S buffer();

	protected abstract @Nullable S storageAt(Direction direction);

	protected abstract boolean accepts(S storage);

	protected abstract boolean gives(S storage);

	protected abstract void transfer(S from, S to);

	public @Nullable S storageFor(@Nullable Direction side) {
		return side == null || mode(side) != ConduitMode.DISABLED ? buffer() : null;
	}

	@Override
	protected boolean hasStorageAt(Direction direction) {
		return storageAt(direction) != null;
	}

	@Override
	protected boolean connectsToStorage() {
		return true;
	}

	@Override
	protected void contactWith(Direction direction) {
		S other = storageAt(direction);
		if (other == null) {
			return;
		}
		if (accepts(other)) {
			transfer(buffer(), other);
		} else if (gives(other)) {
			transfer(other, buffer());
		}
	}

	@Override
	protected void pullFrom(Direction direction) {
		S other = storageAt(direction);
		if (other != null) {
			transfer(other, buffer());
		}
	}

	@Override
	protected void pushTo(Direction direction) {
		S other = storageAt(direction);
		if (other != null) {
			transfer(buffer(), other);
		}
	}
}
