package de.zonlykroks.isotopia.menu;

import de.zonlykroks.isotopia.platform.Platform;
import de.zonlykroks.isotopia.transfer.FluidVariant;
import de.zonlykroks.isotopia.transfer.Storage;
import de.zonlykroks.isotopia.transfer.StorageUtil;
import de.zonlykroks.isotopia.transfer.Transaction;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;

public final class FluidCursor {
	private FluidCursor() {
	}

	public static boolean interact(Player player, AbstractContainerMenu menu, Storage<FluidVariant> tank) {
		Storage<FluidVariant> held = Platform.get().fluidStorageOnCursor(player, menu);
		return held != null && (move(tank, held) || move(held, tank));
	}

	private static boolean move(Storage<FluidVariant> from, Storage<FluidVariant> to) {
		try (Transaction transaction = Transaction.openOuter()) {
			if (StorageUtil.move(from, to, Long.MAX_VALUE, transaction) > 0) {
				transaction.commit();
				return true;
			}
			return false;
		}
	}
}
