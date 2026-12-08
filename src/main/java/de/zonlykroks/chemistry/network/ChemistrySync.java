package de.zonlykroks.chemistry.network;

import de.zonlykroks.chemistry.Chemistry;
import de.zonlykroks.chemistry.chem.Reaction;
import de.zonlykroks.chemistry.chem.ReactionType;
import de.zonlykroks.chemistry.chem.Reactions;
import de.zonlykroks.chemistry.config.ChemistryConfig;
import de.zonlykroks.chemistry.config.ConfigFile;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerConfigurationConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerConfigurationNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

/**
 * Sends the server's reactions and config to clients: while they join (in the configuration phase, before the recipe
 * viewer builds its recipes) and after every {@code /reload}.
 */
public final class ChemistrySync {
	private static final int MAX_SIZE = 16 * 1024 * 1024;

	private ChemistrySync() {
	}

	public record Payload(List<Reaction> reactions, String config) implements CustomPacketPayload {
		public static final Type<Payload> TYPE = new Type<>(Chemistry.id("sync"));
		public static final StreamCodec<FriendlyByteBuf, Payload> CODEC = StreamCodec.of(Payload::write, Payload::read);

		public static Payload current() {
			return new Payload(List.copyOf(Reactions.all()), ConfigFile.toJson(ChemistryConfig.local()));
		}

		@Override
		public Type<Payload> type() {
			return TYPE;
		}

		private static void write(FriendlyByteBuf buf, Payload payload) {
			buf.writeVarInt(payload.reactions().size());
			for (Reaction reaction : payload.reactions()) {
				buf.writeUtf(reaction.id());
				writeAmounts(buf, reaction.inputs());
				writeAmounts(buf, reaction.outputs());
				buf.writeVarInt(reaction.temperatureKelvin());
				buf.writeVarInt(reaction.maxTemperatureKelvin());
				buf.writeVarInt(reaction.minPressureBar());
				buf.writeVarInt(reaction.catalysts().size());
				reaction.catalysts().forEach(buf::writeUtf);
				buf.writeEnum(reaction.type());
			}
			buf.writeUtf(payload.config(), Integer.MAX_VALUE);
		}

		private static Payload read(FriendlyByteBuf buf) {
			int count = buf.readVarInt();
			List<Reaction> reactions = new ArrayList<>(count);
			for (int i = 0; i < count; i++) {
				reactions.add(new Reaction(
					buf.readUtf(),
					readAmounts(buf),
					readAmounts(buf),
					buf.readVarInt(),
					buf.readVarInt(),
					buf.readVarInt(),
					readStrings(buf),
					buf.readEnum(ReactionType.class)
				));
			}
			return new Payload(reactions, buf.readUtf(Integer.MAX_VALUE));
		}

		private static List<String> readStrings(FriendlyByteBuf buf) {
			int size = buf.readVarInt();
			List<String> strings = new ArrayList<>(size);
			for (int i = 0; i < size; i++) {
				strings.add(buf.readUtf());
			}
			return List.copyOf(strings);
		}

		private static void writeAmounts(FriendlyByteBuf buf, Map<String, Integer> amounts) {
			buf.writeVarInt(amounts.size());
			amounts.forEach((id, amount) -> {
				buf.writeUtf(id);
				buf.writeVarInt(amount);
			});
		}

		private static Map<String, Integer> readAmounts(FriendlyByteBuf buf) {
			int size = buf.readVarInt();
			Map<String, Integer> amounts = new LinkedHashMap<>();
			for (int i = 0; i < size; i++) {
				amounts.put(buf.readUtf(), buf.readVarInt());
			}
			return amounts;
		}
	}

	public static void register() {
		PayloadTypeRegistry.clientboundConfiguration().registerLarge(Payload.TYPE, Payload.CODEC, MAX_SIZE);
		PayloadTypeRegistry.clientboundPlay().registerLarge(Payload.TYPE, Payload.CODEC, MAX_SIZE);

		ServerConfigurationConnectionEvents.CONFIGURE.register((handler, server) -> {
			if (ServerConfigurationNetworking.canSend(handler, Payload.TYPE)) {
				ServerConfigurationNetworking.send(handler, Payload.current());
			}
		});
		ServerLifecycleEvents.END_DATA_PACK_RELOAD.register((server, resources, success) -> {
			if (success) {
				sendToAll(server);
			}
		});
	}

	private static void sendToAll(MinecraftServer server) {
		Payload payload = Payload.current();
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			if (ServerPlayNetworking.canSend(player, Payload.TYPE)) {
				ServerPlayNetworking.send(player, payload);
			}
		}
	}
}
