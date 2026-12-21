package de.zonlykroks.chemistry.neoforge;

import de.zonlykroks.chemistry.world.ChemistryWorldgen;

import com.mojang.serialization.MapCodec;

import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.ModifiableBiomeInfo;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

public record OreBiomeModifier() implements BiomeModifier {
	public static final MapCodec<OreBiomeModifier> CODEC = MapCodec.unit(new OreBiomeModifier());

	@Override
	public void modify(RegistryAccess registries, Holder<Biome> biome, Phase phase, ModifiableBiomeInfo.BiomeInfo.Builder builder) {
		if (phase != Phase.ADD || !biome.is(BiomeTags.IS_OVERWORLD)) {
			return;
		}
		HolderGetter<PlacedFeature> features = registries.lookupOrThrow(Registries.PLACED_FEATURE);
		ChemistryWorldgen.enabledOres().forEach(ore ->
			builder.getGenerationSettings().addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, features.getOrThrow(ore)));
	}

	@Override
	public MapCodec<OreBiomeModifier> codec() {
		return CODEC;
	}
}
