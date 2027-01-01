package de.zonlykroks.isotopia.block.conduit;

import de.zonlykroks.kroklib.block.ServerTicking;
import de.zonlykroks.kroklib.transfer.TransferPlatform;

import java.util.EnumMap;
import java.util.Map;

import org.jspecify.annotations.NonNull;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public abstract class ConduitBlockEntity extends BlockEntity implements ServerTicking {
	private static final int TICKS_PER_TRANSFER = 2;
	private static final int TICKS_PER_REFRESH = 20;

	private final Map<Direction, ConduitMode> modes = new EnumMap<>(Direction.class);

	protected ConduitBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
		for (Direction direction : Direction.values()) {
			modes.put(direction, ConduitMode.CONNECT);
		}
	}

	protected abstract boolean hasStorageAt(Direction direction);

	protected abstract void pullFrom(Direction direction);

	protected abstract void pushTo(Direction direction);

	protected abstract void balanceWith(ConduitBlockEntity other);

	// whether CONNECT also links to machines, not just other conduits
	protected boolean connectsToStorage() {
		return false;
	}

	protected void contactWith(Direction direction) {
	}

	protected abstract void saveBuffer(ValueOutput output);

	protected abstract void loadBuffer(ValueInput input);

	public ConduitMode mode(Direction direction) {
		return modes.get(direction);
	}

	public ConduitMode cycleMode(Direction direction) {
		ConduitMode next = modes.get(direction).next();
		modes.put(direction, next);
		setChanged();
		refreshConnections();
		TransferPlatform.get().storagesChanged(level, worldPosition);
		return next;
	}

	public void refreshConnections() {
		if (level == null || level.isClientSide()) {
			return;
		}
		BlockState state = getBlockState();
		BlockState updated = state;
		for (Direction direction : Direction.values()) {
			updated = updated.setValue(ConduitBlock.FACE_PROPERTIES.get(direction), visibleMode(direction));
		}
		if (updated != state) {
			level.setBlock(worldPosition, updated, Block.UPDATE_CLIENTS);
		}
	}

	private ConduitMode visibleMode(Direction direction) {
		ConduitMode mode = modes.get(direction);
		boolean connected = switch (mode) {
			case DISABLED -> false;
			case CONNECT -> neighbourConduit(direction) != null || (connectsToStorage() && hasStorageAt(direction));
			case EXTRACT, INSERT -> hasStorageAt(direction);
		};
		return connected ? mode : ConduitMode.DISABLED;
	}

	private ConduitBlockEntity neighbourConduit(Direction direction) {
		if (level.getBlockEntity(worldPosition.relative(direction)) instanceof ConduitBlockEntity other
			&& other.getType() == getType()
			&& other.mode(direction.getOpposite()) == ConduitMode.CONNECT) {
			return other;
		}
		return null;
	}

	@Override
	public void serverTick(Level tickLevel, BlockPos pos, BlockState state) {
		long time = tickLevel.getGameTime();
		if (time % TICKS_PER_REFRESH == 0) {
			refreshConnections();
		}
		if (time % TICKS_PER_TRANSFER != 0) {
			return;
		}
		for (Direction direction : Direction.values()) {
			switch (modes.get(direction)) {
				case CONNECT -> {
					ConduitBlockEntity other = neighbourConduit(direction);
					if (other != null) {
						balanceWith(other);
					} else if (connectsToStorage()) {
						contactWith(direction);
					}
				}
				case EXTRACT -> pullFrom(direction);
				case INSERT -> pushTo(direction);
				case DISABLED -> {
				}
			}
		}
	}

	@Override
	protected void saveAdditional(@NonNull ValueOutput output) {
		super.saveAdditional(output);
		modes.forEach((direction, mode) -> output.putInt("mode_" + direction.getName(), mode.ordinal()));
		saveBuffer(output);
	}

	@Override
	protected void loadAdditional(@NonNull ValueInput input) {
		super.loadAdditional(input);
		for (Direction direction : Direction.values()) {
			modes.put(direction, ConduitMode.values()[input.getIntOr("mode_" + direction.getName(), ConduitMode.CONNECT.ordinal())]);
		}
		loadBuffer(input);
	}
}
