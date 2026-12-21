package de.zonlykroks.chemistry.neoforge;

import de.zonlykroks.chemistry.Chemistry;
import de.zonlykroks.chemistry.chem.CompositionLoader;
import de.zonlykroks.chemistry.chem.reaction.ReactionLoader;
import de.zonlykroks.chemistry.command.ChemistryCommands;
import de.zonlykroks.chemistry.guide.GuideRecipes;
import de.zonlykroks.chemistry.network.ChemistrySync;
import de.zonlykroks.chemistry.radiation.RadiationEffects;
import de.zonlykroks.chemistry.registry.ChemistryRegistry;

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

@Mod(Chemistry.MOD_ID)
public class ChemistryNeoForge {
	private static final String NETWORK_VERSION = "1";

	public ChemistryNeoForge(IEventBus modBus) {
		Chemistry.loadData();

		modBus.addListener(ChemistryNeoForge::register);
		modBus.addListener(NeoForgeTransfer::exposeStorages);
		modBus.addListener(ChemistryNeoForge::registerPayloads);
		modBus.addListener(ChemistryNeoForge::registerConfigurationTasks);
		modBus.addListener((FMLCommonSetupEvent event) -> event.enqueueWork(Chemistry::warnAboutMissingFormulas));

		NeoForge.EVENT_BUS.addListener(ChemistryNeoForge::addReloadListeners);
		NeoForge.EVENT_BUS.addListener((RegisterCommandsEvent event) -> ChemistryCommands.register(event.getDispatcher()));
		NeoForge.EVENT_BUS.addListener((ServerTickEvent.Post event) -> RadiationEffects.tick(event.getServer()));
		// before Modonomicon sends its books
		NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, ChemistryNeoForge::syncDatapacks);
	}

	private static void register(RegisterEvent event) {
		// all registries are open here
		if (event.getRegistryKey().equals(Registries.BLOCK)) {
			ChemistryRegistry.get().registerAll();
		}
		event.register(NeoForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS, Chemistry.id("ores"), () -> OreBiomeModifier.CODEC);
	}

	private static void registerPayloads(RegisterPayloadHandlersEvent event) {
		event.registrar(NETWORK_VERSION).commonToClient(ChemistrySync.Payload.TYPE, ChemistrySync.Payload.CODEC);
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
			PacketDistributor.sendToAllPlayers(ChemistrySync.Payload.current());
		}
	}

	private record SyncTask(ServerConfigurationPacketListener listener) implements ICustomConfigurationTask {
		private static final Type TYPE = new Type(Chemistry.id("sync").toString());

		@Override
		public void run(Consumer<CustomPacketPayload> sender) {
			sender.accept(ChemistrySync.Payload.current());
			listener.finishCurrentTask(TYPE);
		}

		@Override
		public Type type() {
			return TYPE;
		}
	}
}
