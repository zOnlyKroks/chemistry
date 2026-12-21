package de.zonlykroks.chemistry.fabric;

import de.zonlykroks.chemistry.Chemistry;
import de.zonlykroks.chemistry.chem.CompositionLoader;
import de.zonlykroks.chemistry.chem.reaction.ReactionLoader;
import de.zonlykroks.chemistry.command.ChemistryCommands;
import de.zonlykroks.chemistry.guide.GuideRecipes;
import de.zonlykroks.chemistry.network.ChemistrySync;
import de.zonlykroks.chemistry.radiation.RadiationEffects;
import de.zonlykroks.chemistry.registry.ChemistryRegistry;
import de.zonlykroks.chemistry.world.ChemistryWorldgen;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerConfigurationConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerConfigurationNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;

import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.level.levelgen.GenerationStep;

public class ChemistryFabric implements ModInitializer {
	private static final Identifier GUIDE_PHASE = Chemistry.id("guide_recipes");

	@Override
	public void onInitialize() {
		Chemistry.loadData();
		ChemistryRegistry.get().registerAll();
		FabricTransfer.exposeStorages();
		ChemistryWorldgen.enabledOres().forEach(ore -> BiomeModifications.addFeature(
			BiomeSelectors.foundInOverworld(), GenerationStep.Decoration.UNDERGROUND_ORES, ore));
		ServerTickEvents.END_SERVER_TICK.register(RadiationEffects::tick);
		ResourceLoader.get(PackType.SERVER_DATA).registerReloadListener(ReactionLoader.ID, new ReactionLoader());
		ResourceLoader.get(PackType.SERVER_DATA).registerReloadListener(CompositionLoader.ID, new CompositionLoader());
		CommandRegistrationCallback.EVENT.register((dispatcher, registry, environment) -> ChemistryCommands.register(dispatcher));
		registerGuide();
		registerSync();
		Chemistry.warnAboutMissingFormulas();
	}

	private static void registerGuide() {
		ServerLifecycleEvents.SYNC_DATA_PACK_CONTENTS.addPhaseOrdering(GUIDE_PHASE, Event.DEFAULT_PHASE);
		ServerLifecycleEvents.SYNC_DATA_PACK_CONTENTS.register(GUIDE_PHASE,
			(player, joined) -> GuideRecipes.fillIfMissing(player.level().registryAccess()));
	}

	private static void registerSync() {
		PayloadTypeRegistry.clientboundConfiguration().registerLarge(ChemistrySync.Payload.TYPE, ChemistrySync.Payload.CODEC, ChemistrySync.MAX_SIZE);
		PayloadTypeRegistry.clientboundPlay().registerLarge(ChemistrySync.Payload.TYPE, ChemistrySync.Payload.CODEC, ChemistrySync.MAX_SIZE);

		ServerConfigurationConnectionEvents.CONFIGURE.register((handler, server) -> {
			if (ServerConfigurationNetworking.canSend(handler, ChemistrySync.Payload.TYPE)) {
				ServerConfigurationNetworking.send(handler, ChemistrySync.Payload.current());
			}
		});
		ServerLifecycleEvents.END_DATA_PACK_RELOAD.register((server, resources, success) -> {
			if (success) {
				sendToAll(server);
			}
		});
	}

	private static void sendToAll(MinecraftServer server) {
		ChemistrySync.Payload payload = ChemistrySync.Payload.current();
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			if (ServerPlayNetworking.canSend(player, ChemistrySync.Payload.TYPE)) {
				ServerPlayNetworking.send(player, payload);
			}
		}
	}
}
