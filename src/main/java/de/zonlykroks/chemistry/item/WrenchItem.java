package de.zonlykroks.chemistry.item;

import de.zonlykroks.chemistry.block.conduit.ConduitBlockEntity;
import de.zonlykroks.chemistry.block.conduit.ConduitMode;

import org.jspecify.annotations.NonNull;

import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;

public class WrenchItem extends Item {
	public WrenchItem(Properties properties) {
		super(properties);
	}

	@Override
	public @NonNull InteractionResult useOn(UseOnContext context) {
		if (!(context.getLevel().getBlockEntity(context.getClickedPos()) instanceof ConduitBlockEntity conduit)) {
			return InteractionResult.PASS;
		}
		if (!context.getLevel().isClientSide()) {
			Direction face = context.getClickedFace();
			ConduitMode mode = conduit.cycleMode(face);
			Player player = context.getPlayer();
			if (player != null) {
				player.sendOverlayMessage(Component.literal(face.getName() + ": " + mode.label()));
			}
		}
		return InteractionResult.SUCCESS;
	}
}
