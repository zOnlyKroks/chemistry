package de.zonlykroks.chemistry.block.vent;

import de.zonlykroks.chemistry.chem.ChemistryData;
import de.zonlykroks.chemistry.chem.MatterState;
import de.zonlykroks.chemistry.menu.machine.VoidMenu;
import de.zonlykroks.chemistry.registry.ChemistryRegistry;
import de.zonlykroks.chemistry.transfer.FluidVariant;
import de.zonlykroks.chemistry.transfer.InsertionOnlyStorage;
import de.zonlykroks.chemistry.transfer.SidedStorageBlockEntity;
import de.zonlykroks.chemistry.transfer.Storage;
import de.zonlykroks.chemistry.transfer.TransactionContext;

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
	public static final Predicate<ItemStack> FILTER_ACCEPTS = stack -> ChemistryRegistry.get().materials().substanceOfCell(stack.getItem()).isPresent();

	private final Storage<FluidVariant> sink = new Sink();

	public GasVentBlockEntity(BlockPos pos, BlockState state) {
		super(ChemistryRegistry.get().machines().gasVent().type(), pos, state, FILTER_ACCEPTS);
	}

	@Override
	protected MenuType<VoidMenu> menuType() {
		return ChemistryRegistry.get().machines().gasVent().menu();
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
		ChemistryRegistry registry = ChemistryRegistry.get();
		Optional<String> substance = registry.materials().substanceOf(variant.getFluid());
		if (substance.isEmpty() || ChemistryData.get().require(substance.get()).state() != MatterState.GAS) {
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
