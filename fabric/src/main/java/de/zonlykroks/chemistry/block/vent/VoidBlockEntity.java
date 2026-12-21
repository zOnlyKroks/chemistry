package de.zonlykroks.chemistry.block.vent;

import de.zonlykroks.chemistry.block.MachineBlockEntity;
import de.zonlykroks.chemistry.menu.machine.VoidMenu;

import java.util.function.Predicate;

import org.jspecify.annotations.NonNull;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public abstract class VoidBlockEntity extends MachineBlockEntity {
	public static final int DATA_MODE = 1;
	public static final int DATA_COUNT = 2;

	private static final int PARTICLE_INTERVAL_TICKS = 4;

	protected final SimpleContainer filter;
	private final Predicate<ItemStack> filterAccepts;
	private final ContainerData data = syncData(DATA_COUNT, this::dataValue);
	private FilterMode mode = FilterMode.ALL;
	private boolean ventedSinceLastPuff;

	protected VoidBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, Predicate<ItemStack> filterAccepts) {
		super(type, pos, state);
		this.filterAccepts = filterAccepts;
		this.filter = container(1, filterAccepts);
	}

	private int dataValue(int id) {
		return mode.ordinal();
	}

	protected abstract MenuType<VoidMenu> menuType();

	protected abstract ParticleOptions puff();

	protected FilterMode mode() {
		return mode;
	}

	protected void markVented() {
		ventedSinceLastPuff = true;
	}

	public void cycleMode() {
		mode = mode.next();
		setChanged();
	}

	@Override
	public void serverTick(Level level, BlockPos pos, BlockState state) {
		if (ventedSinceLastPuff && level instanceof ServerLevel serverLevel && level.getGameTime() % PARTICLE_INTERVAL_TICKS == 0) {
			serverLevel.sendParticles(puff(), pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 3, 0.15, 0.05, 0.15, 0.01);
			ventedSinceLastPuff = false;
		}
	}

	@Override
	public AbstractContainerMenu createMenu(int containerId, @NonNull Inventory inventory, @NonNull Player player) {
		return new VoidMenu(menuType(), containerId, inventory, filter, data, filterAccepts, this::cycleMode);
	}

	@Override
	protected void saveAdditional(@NonNull ValueOutput output) {
		super.saveAdditional(output);
		output.putInt("mode", mode.ordinal());
	}

	@Override
	protected void loadAdditional(@NonNull ValueInput input) {
		super.loadAdditional(input);
		mode = FilterMode.values()[Math.clamp(input.getIntOr("mode", 0), 0, FilterMode.values().length - 1)];
	}
}
