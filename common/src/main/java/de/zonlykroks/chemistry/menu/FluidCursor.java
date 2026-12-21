package de.zonlykroks.chemistry.menu;

import de.zonlykroks.chemistry.platform.Platform;
import de.zonlykroks.chemistry.transfer.FluidVariant;
import de.zonlykroks.chemistry.transfer.Storage;
import de.zonlykroks.chemistry.transfer.StorageUtil;
import de.zonlykroks.chemistry.transfer.Transaction;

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
