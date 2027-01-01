package de.zonlykroks.isotopia.block;

import de.zonlykroks.kroklib.block.ServerTicking;
import de.zonlykroks.kroklib.menu.ReadOnlyData;
import de.zonlykroks.kroklib.transfer.EnergyStorage;
import de.zonlykroks.kroklib.transfer.SimpleEnergyStorage;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiPredicate;
import java.util.function.IntUnaryOperator;
import java.util.function.Predicate;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public abstract class MachineBlockEntity extends BlockEntity implements MenuProvider, ServerTicking {
	public static final int DATA_ENERGY = 0;
	public static final int ENERGY_ABSENT = -1;

	protected static final Container NO_ITEMS = new SimpleContainer(0);

	private final List<SimpleContainer> containers = new ArrayList<>();
	private SimpleEnergyStorage energy;

	protected MachineBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}

	protected SimpleContainer container(int size) {
		return container(size, stack -> true);
	}

	protected SimpleContainer container(int size, Predicate<ItemStack> filter) {
		return container(size, (slot, stack) -> filter.test(stack));
	}

	protected SimpleContainer container(int size, BiPredicate<Integer, ItemStack> filter) {
		SimpleContainer container = new SimpleContainer(size) {
			@Override
			public void setChanged() {
				super.setChanged();
				MachineBlockEntity.this.setChanged();
			}

			@Override
			public boolean canPlaceItem(int slot, @NonNull ItemStack stack) {
				return filter.test(slot, stack);
			}
		};
		containers.add(container);
		return container;
	}

	protected SimpleEnergyStorage energy(long capacity, long maxInsert, long maxExtract) {
		energy = new SimpleEnergyStorage(capacity, maxInsert, maxExtract) {
			@Override
			protected void onFinalCommit() {
				setChanged();
			}
		};
		return energy;
	}

	public @Nullable EnergyStorage energyStorage() {
		return energy;
	}

	protected boolean drawEnergy(long amount) {
		if (energy == null || energy.amount < amount) {
			return false;
		}
		energy.amount -= amount;
		setChanged();
		return true;
	}

	protected void addEnergy(long amount) {
		if (energy != null) {
			energy.amount = Math.min(energy.capacity, energy.amount + amount);
			setChanged();
		}
	}

	protected boolean hasEnergy(long amount) {
		return energy != null && energy.amount >= amount;
	}

	protected long drawEnergyUpTo(long maximum) {
		if (energy == null) {
			return 0;
		}
		long drawn = Math.min(maximum, energy.amount);
		if (drawn > 0) {
			energy.amount -= drawn;
			setChanged();
		}
		return drawn;
	}

	protected ContainerData syncData(int count, IntUnaryOperator machineValues) {
		return new ReadOnlyData(count, id -> id == DATA_ENERGY ? energyPermille() : machineValues.applyAsInt(id));
	}

	private int energyPermille() {
		return energy == null ? ENERGY_ABSENT : (int) (energy.amount * 1000 / energy.capacity);
	}

	@Override
	public void serverTick(Level level, BlockPos pos, BlockState state) {
	}

	public boolean interact(ItemStack stack, Player player, InteractionHand hand) {
		return false;
	}

	@Override
	public @NonNull Component getDisplayName() {
		return Component.translatable(getBlockState().getBlock().getDescriptionId());
	}

	@Override
	public void preRemoveSideEffects(@NonNull BlockPos pos, @NonNull BlockState state) {
		if (level != null) {
			containers.forEach(container -> Containers.dropContents(level, pos, container));
		}
	}

	@Override
	protected void saveAdditional(@NonNull ValueOutput output) {
		super.saveAdditional(output);
		for (int i = 0; i < containers.size(); i++) {
			containers.get(i).storeAsItemList(output.list("container" + i, ItemStack.CODEC));
		}
		if (energy != null) {
			output.putLong("energy", energy.amount);
		}
	}

	@Override
	protected void loadAdditional(@NonNull ValueInput input) {
		super.loadAdditional(input);
		for (int i = 0; i < containers.size(); i++) {
			containers.get(i).fromItemList(input.listOrEmpty("container" + i, ItemStack.CODEC));
		}
		if (energy != null) {
			energy.amount = Math.min(energy.capacity, input.getLongOr("energy", 0L));
		}
	}
}
