package de.zonlykroks.isotopia.neoforge;

import de.zonlykroks.isotopia.Isotopia;
import de.zonlykroks.isotopia.chem.CompositionLoader;
import de.zonlykroks.isotopia.chem.reaction.ReactionLoader;
import de.zonlykroks.isotopia.command.IsotopiaCommands;
import de.zonlykroks.isotopia.guide.GuideRecipes;
import de.zonlykroks.isotopia.network.IsotopiaSync;
import de.zonlykroks.isotopia.radiation.RadiationEffects;
import de.zonlykroks.isotopia.registry.IsotopiaRegistry;

import java.util.function.Consumer;

import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddServerReloadListenersEvent;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.configuration.ICustomConfigurationTask;
import net.neoforged.neoforge.network.event.RegisterConfigurationTasksEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.configuration.ServerConfigurationPacketListener;

@Mod(Isotopia.MOD_ID)
public class IsotopiaNeoForge {
	private static final String NETWORK_VERSION = "1";

	public IsotopiaNeoForge(IEventBus modBus) {
		Isotopia.loadData();

		modBus.addListener(IsotopiaNeoForge::register);
		modBus.addListener(NeoForgeTransfer::exposeStorages);
		modBus.addListener(IsotopiaNeoForge::registerPayloads);
		modBus.addListener(IsotopiaNeoForge::registerConfigurationTasks);
		modBus.addListener((FMLCommonSetupEvent event) -> event.enqueueWork(Isotopia::warnAboutMissingFormulas));

		NeoForge.EVENT_BUS.addListener(IsotopiaNeoForge::addReloadListeners);
		NeoForge.EVENT_BUS.addListener((RegisterCommandsEvent event) -> IsotopiaCommands.register(event.getDispatcher()));
		NeoForge.EVENT_BUS.addListener((ServerTickEvent.Post event) -> RadiationEffects.tick(event.getServer()));
		// before Modonomicon sends its books
		NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, IsotopiaNeoForge::syncDatapacks);
	}

	private static void register(RegisterEvent event) {
		// all registries are open here
		if (event.getRegistryKey().equals(Registries.BLOCK)) {
			IsotopiaRegistry.get().registerAll();
		}
		event.register(NeoForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS, Isotopia.id("ores"), () -> OreBiomeModifier.CODEC);
	}

	private static void registerPayloads(RegisterPayloadHandlersEvent event) {
		event.registrar(NETWORK_VERSION).commonToClient(IsotopiaSync.Payload.TYPE, IsotopiaSync.Payload.CODEC);
	}

	private static void registerConfigurationTasks(RegisterConfigurationTasksEvent event) {
		event.register(new SyncTask(event.getListener()));
	}

	private static void addReloadListeners(AddServerReloadListenersEvent event) {
		event.addListener(ReactionLoader.ID, new ReactionLoader());
		event.addListener(CompositionLoader.ID, new CompositionLoader());
	}

	private static void syncDatapacks(OnDatapackSyncEvent event) {
		GuideRecipes.fillIfMissing(event.getPlayerList().getServer().registryAccess());
		if (event.getPlayer() == null) {
			PacketDistributor.sendToAllPlayers(IsotopiaSync.Payload.current());
		}
	}

	private record SyncTask(ServerConfigurationPacketListener listener) implements ICustomConfigurationTask {
		private static final Type TYPE = new Type(Isotopia.id("sync").toString());

		@Override
		public void run(Consumer<CustomPacketPayload> sender) {
			sender.accept(IsotopiaSync.Payload.current());
			listener.finishCurrentTask(TYPE);
		}

		@Override
		public Type type() {
			return TYPE;
		}
	}
}
