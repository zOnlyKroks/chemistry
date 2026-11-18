package de.zonlykroks.chemistry.block.conduit;

import de.zonlykroks.chemistry.block.TickingEntityBlock;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Supplier;

import org.jspecify.annotations.NonNull;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import org.jspecify.annotations.Nullable;

public class ConduitBlock extends TickingEntityBlock {
	public static final Map<Direction, EnumProperty<ConduitMode>> FACE_PROPERTIES = new EnumMap<>(Direction.class);

	private static final VoxelShape CORE = Block.box(5, 5, 5, 11, 11, 11);
	private static final Map<Direction, VoxelShape> ARMS = new EnumMap<>(Direction.class);
	private static final VoxelShape[] SHAPES = new VoxelShape[1 << Direction.values().length];

	static {
		for (Direction direction : Direction.values()) {
			FACE_PROPERTIES.put(direction, EnumProperty.create(direction.getName(), ConduitMode.class));
		}
		ARMS.put(Direction.NORTH, Block.box(5, 5, 0, 11, 11, 5));
		ARMS.put(Direction.SOUTH, Block.box(5, 5, 11, 11, 11, 16));
		ARMS.put(Direction.WEST, Block.box(0, 5, 5, 5, 11, 11));
		ARMS.put(Direction.EAST, Block.box(11, 5, 5, 16, 11, 11));
		ARMS.put(Direction.DOWN, Block.box(5, 0, 5, 11, 5, 11));
		ARMS.put(Direction.UP, Block.box(5, 11, 5, 11, 16, 11));
		for (int mask = 0; mask < SHAPES.length; mask++) {
			VoxelShape shape = CORE;
			for (Direction direction : Direction.values()) {
				if ((mask >> direction.ordinal() & 1) == 1) {
					shape = Shapes.or(shape, ARMS.get(direction));
				}
			}
			SHAPES[mask] = shape;
		}
	}

	public ConduitBlock(Properties properties, Supplier<? extends BlockEntityType<?>> type, BlockEntityType.BlockEntitySupplier<? extends ConduitBlockEntity> factory) {
		super(properties, type, factory);
		BlockState state = stateDefinition.any();
		for (EnumProperty<ConduitMode> property : FACE_PROPERTIES.values()) {
			state = state.setValue(property, ConduitMode.DISABLED);
		}
		registerDefaultState(state);
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.@NonNull Builder<Block, BlockState> builder) {
		FACE_PROPERTIES.values().forEach(builder::add);
	}

	@Override
	protected @NonNull VoxelShape getShape(@NonNull BlockState state, @NonNull BlockGetter level, @NonNull BlockPos pos, @NonNull CollisionContext context) {
		int mask = 0;
		for (Direction direction : Direction.values()) {
			if (state.getValue(FACE_PROPERTIES.get(direction)) != ConduitMode.DISABLED) {
				mask |= 1 << direction.ordinal();
			}
		}
		return SHAPES[mask];
	}

	@Override
	protected void neighborChanged(@NonNull BlockState state, @NonNull Level level, @NonNull BlockPos pos, @NonNull Block block, @Nullable Orientation orientation, boolean movedByPiston) {
		if (!level.isClientSide() && level.getBlockEntity(pos) instanceof ConduitBlockEntity conduit) {
			conduit.refreshConnections();
		}
	}
}
