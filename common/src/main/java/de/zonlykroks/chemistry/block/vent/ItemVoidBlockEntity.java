package de.zonlykroks.chemistry.block.vent;

import de.zonlykroks.chemistry.menu.machine.VoidMenu;
import de.zonlykroks.chemistry.registry.ChemistryRegistry;
import de.zonlykroks.chemistry.transfer.InsertionOnlyStorage;
import de.zonlykroks.chemistry.transfer.ItemVariant;
import de.zonlykroks.chemistry.transfer.SidedStorageBlockEntity;
import de.zonlykroks.chemistry.transfer.Storage;
import de.zonlykroks.chemistry.transfer.TransactionContext;

import java.util.function.Predicate;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

public class ItemVoidBlockEntity extends VoidBlockEntity implements SidedStorageBlockEntity {
	public static final Predicate<ItemStack> FILTER_ACCEPTS = stack -> true;

	private final Storage<ItemVariant> sink = new Sink();

	public ItemVoidBlockEntity(BlockPos pos, BlockState state) {
		super(ChemistryRegistry.get().machines().itemVoid().type(), pos, state, FILTER_ACCEPTS);
	}

	@Override
	protected MenuType<VoidMenu> menuType() {
		return ChemistryRegistry.get().machines().itemVoid().menu();
	}

	@Override
	protected ParticleOptions puff() {
		return ParticleTypes.SMOKE;
	}

	@Override
	public @Nullable Storage<ItemVariant> getItemStorage(@Nullable Direction side) {
		return sink;
	}

	private boolean admits(ItemVariant variant) {
		ItemStack filtered = filter.getItem(0);
		return mode().admits(!filtered.isEmpty(), variant.getItem() == filtered.getItem());
	}

	private final class Sink implements InsertionOnlyStorage<ItemVariant> {
		@Override
		public long insert(ItemVariant variant, long maxAmount, TransactionContext transaction) {
			if (!admits(variant)) {
				return 0;
			}
			markVented();
			return maxAmount;
		}

		@Override
		public boolean accepts(ItemVariant variant) {
			return admits(variant);
		}

		@Override
		public ItemVariant getResource() {
			return ItemVariant.blank();
		}
	}
}
