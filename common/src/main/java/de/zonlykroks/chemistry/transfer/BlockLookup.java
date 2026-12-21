package de.zonlykroks.chemistry.transfer;

import de.zonlykroks.chemistry.block.pressure.PressureSource;
import de.zonlykroks.chemistry.block.thermal.ThermalStorage;
import de.zonlykroks.chemistry.platform.Platform;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.BiFunction;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

public final class BlockLookup<T> {
	public static final BlockLookup<Storage<FluidVariant>> FLUID = new BlockLookup<>(Platform.get()::findFluidStorage);
	public static final BlockLookup<Storage<ItemVariant>> ITEM = new BlockLookup<>(Platform.get()::findItemStorage);
	public static final BlockLookup<EnergyStorage> ENERGY = new BlockLookup<>(Platform.get()::findEnergyStorage);
	public static final BlockLookup<ThermalStorage> THERMAL = new BlockLookup<>((_, _, _) -> null);
	public static final BlockLookup<PressureSource> PRESSURE = new BlockLookup<>((_, _, _) -> null);

	private final Map<BlockEntityType<?>, BiFunction<BlockEntity, @Nullable Direction, @Nullable T>> providers = new LinkedHashMap<>();
	private final Finder<T> otherMods;

	private BlockLookup(Finder<T> otherMods) {
		this.otherMods = otherMods;
	}

	@FunctionalInterface
	public interface Finder<T> {
		@Nullable T find(Level level, BlockPos pos, Direction side);
	}

	@SuppressWarnings("unchecked")
	public <E extends BlockEntity> void register(BlockEntityType<E> type, BiFunction<E, @Nullable Direction, @Nullable T> provider) {
		providers.put(type, (BiFunction<BlockEntity, @Nullable Direction, @Nullable T>) provider);
	}

	public Map<BlockEntityType<?>, BiFunction<BlockEntity, @Nullable Direction, @Nullable T>> providers() {
		return Collections.unmodifiableMap(providers);
	}

	public @Nullable T find(Level level, BlockPos pos, Direction side) {
		BlockEntity entity = level.getBlockEntity(pos);
		var provider = entity == null ? null : providers.get(entity.getType());
		return provider != null ? provider.apply(entity, side) : otherMods.find(level, pos, side);
	}
}
