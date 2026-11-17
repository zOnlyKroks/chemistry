package de.zonlykroks.chemistry.block;

import java.util.function.Supplier;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class TickingEntityBlock extends Block implements EntityBlock {
	private final Supplier<? extends BlockEntityType<?>> type;
	private final BlockEntityType.BlockEntitySupplier<? extends BlockEntity> factory;

	public TickingEntityBlock(Properties properties, Supplier<? extends BlockEntityType<?>> type, BlockEntityType.BlockEntitySupplier<? extends BlockEntity> factory) {
		super(properties);
		this.type = type;
		this.factory = factory;
	}

	@Override
	public @Nullable BlockEntity newBlockEntity(@NonNull BlockPos pos, @NonNull BlockState state) {
		return factory.create(pos, state);
	}

	@Override
	public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, @NonNull BlockState state, @NonNull BlockEntityType<T> blockEntityType) {
		if (level.isClientSide() || blockEntityType != type.get()) {
			return null;
		}
		return (tickLevel, pos, tickState, entity) -> ((ServerTicking) entity).serverTick(tickLevel, pos, tickState);
	}
}
