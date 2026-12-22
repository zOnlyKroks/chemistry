package de.zonlykroks.isotopia.block.vent;

import de.zonlykroks.isotopia.chem.IsotopiaData;
import de.zonlykroks.isotopia.chem.MatterState;
import de.zonlykroks.isotopia.menu.machine.VoidMenu;
import de.zonlykroks.isotopia.registry.IsotopiaRegistry;
import de.zonlykroks.isotopia.transfer.FluidVariant;
import de.zonlykroks.isotopia.transfer.InsertionOnlyStorage;
import de.zonlykroks.isotopia.transfer.SidedStorageBlockEntity;
import de.zonlykroks.isotopia.transfer.Storage;
import de.zonlykroks.isotopia.transfer.TransactionContext;

import java.util.Optional;
import java.util.function.Predicate;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

public class GasVentBlockEntity extends VoidBlockEntity implements SidedStorageBlockEntity {
	public static final Predicate<ItemStack> FILTER_ACCEPTS = stack -> IsotopiaRegistry.get().materials().substanceOfCell(stack.getItem()).isPresent();

	private final Storage<FluidVariant> sink = new Sink();

	public GasVentBlockEntity(BlockPos pos, BlockState state) {
		super(IsotopiaRegistry.get().machines().gasVent().type(), pos, state, FILTER_ACCEPTS);
	}

	@Override
	protected MenuType<VoidMenu> menuType() {
		return IsotopiaRegistry.get().machines().gasVent().menu();
	}

	@Override
	protected ParticleOptions puff() {
		return ParticleTypes.CLOUD;
	}

	@Override
	public @Nullable Storage<FluidVariant> getFluidStorage(@Nullable Direction side) {
		return sink;
	}

	private boolean admits(FluidVariant variant) {
		IsotopiaRegistry registry = IsotopiaRegistry.get();
		Optional<String> substance = registry.materials().substanceOf(variant.getFluid());
		if (substance.isEmpty() || IsotopiaData.get().require(substance.get()).state() != MatterState.GAS) {
			return false;
		}
		Optional<String> filtered = registry.materials().substanceOfCell(filter.getItem(0).getItem());
		return mode().admits(filtered.isPresent(), filtered.equals(substance));
	}

	private final class Sink implements InsertionOnlyStorage<FluidVariant> {
		@Override
		public long insert(FluidVariant variant, long maxAmount, TransactionContext transaction) {
			if (!admits(variant)) {
				return 0;
			}
			markVented();
			return maxAmount;
		}

		@Override
		public boolean accepts(FluidVariant variant) {
			return admits(variant);
		}

		@Override
		public FluidVariant getResource() {
			return FluidVariant.blank();
		}
	}
}
