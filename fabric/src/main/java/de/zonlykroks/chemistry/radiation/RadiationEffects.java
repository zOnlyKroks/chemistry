package de.zonlykroks.chemistry.radiation;

import de.zonlykroks.chemistry.config.ChemistryConfig;
import de.zonlykroks.chemistry.registry.ChemistryRegistry;

import java.util.Locale;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

public final class RadiationEffects {
	private static final int EFFECT_TICKS = 120;

	private RadiationEffects() {
	}

	public static void register() {
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			if (server.getTickCount() % ChemistryConfig.get().radiation.checkIntervalTicks != 0) {
				return;
			}
			for (ServerPlayer player : server.getPlayerList().getPlayers()) {
				double raw = Radiation.rawDose(player);
				double shielding = Radiation.shielding(player);
				double dose = raw * (1 - shielding);
				if (ChemistryConfig.get().radiation.enabled && !player.isCreative() && !player.isSpectator()) {
					apply(player, dose);
				}
				if (holdsGeiger(player)) {
					player.sendOverlayMessage(Component.literal(String.format(Locale.ROOT,
						"Radiation %.1f  (raw %.1f, shielded %d%%)", dose, raw, Math.round(shielding * 100))));
				}
			}
		});
	}

	private static void apply(ServerPlayer player, double dose) {
		if (dose >= ChemistryConfig.get().radiation.mildDose) {
			player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, EFFECT_TICKS, 0));
		}
		if (dose >= ChemistryConfig.get().radiation.severeDose) {
			player.addEffect(new MobEffectInstance(MobEffects.POISON, EFFECT_TICKS, 0));
		}
		if (dose >= ChemistryConfig.get().radiation.lethalDose) {
			player.addEffect(new MobEffectInstance(MobEffects.WITHER, EFFECT_TICKS, 0));
		}
	}

	private static boolean holdsGeiger(ServerPlayer player) {
		var geiger = ChemistryRegistry.get().tools().geiger();
		ItemStack main = player.getMainHandItem();
		ItemStack off = player.getOffhandItem();
		return main.is(geiger) || off.is(geiger);
	}
}
