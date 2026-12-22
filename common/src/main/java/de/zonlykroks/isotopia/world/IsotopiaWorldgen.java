package de.zonlykroks.isotopia.world;

import de.zonlykroks.isotopia.Isotopia;
import de.zonlykroks.isotopia.chem.IsotopiaData;
import de.zonlykroks.isotopia.chem.OreSpec;
import de.zonlykroks.isotopia.config.IsotopiaConfig;
import de.zonlykroks.isotopia.registry.IsotopiaRegistry;

import java.util.List;
import java.util.function.BiConsumer;

import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.feature.BlockReplacement;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.OreFeature;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.HeightRangePlacement;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.TagMatchTest;

public final class IsotopiaWorldgen {
	private IsotopiaWorldgen() {
	}

	public static ResourceKey<Feature> featureKey(String id) {
		return ResourceKey.create(Registries.FEATURE, Isotopia.id("ore_" + id));
	}

	public static ResourceKey<PlacedFeature> placedKey(String id) {
		return ResourceKey.create(Registries.PLACED_FEATURE, Isotopia.id("ore_" + id));
	}

	public static List<ResourceKey<PlacedFeature>> enabledOres() {
		IsotopiaConfig.Worldgen config = IsotopiaConfig.local().worldgen;
		if (!config.oresEnabled) {
			return List.of();
		}
		return IsotopiaRegistry.get().materials().ores().keySet().stream()
			.filter(id -> !config.disabledOres.contains(id))
			.map(IsotopiaWorldgen::placedKey)
			.toList();
	}

	public static void bootstrapFeatures(BootstrapContext<Feature> context) {
		RuleTest stone = new TagMatchTest(BlockTags.STONE_ORE_REPLACEABLES);
		RuleTest deepslate = new TagMatchTest(BlockTags.DEEPSLATE_ORE_REPLACEABLES);
		forEachOre((id, spec) -> {
			BlockState state = IsotopiaRegistry.get().materials().ores().get(id).defaultBlockState();
			List<BlockReplacement> targets = List.of(BlockReplacement.replace(stone, state), BlockReplacement.replace(deepslate, state));
			context.register(featureKey(id), new OreFeature(targets, spec.veinSize()));
		});
	}

	public static void bootstrapPlacedFeatures(BootstrapContext<PlacedFeature> context) {
		HolderGetter<Feature> features = context.lookup(Registries.FEATURE);
		forEachOre((id, spec) -> PlacementUtils.register(
			context,
			placedKey(id),
			features.getOrThrow(featureKey(id)),
			CountPlacement.of(spec.veinsPerChunk()),
			InSquarePlacement.spread(),
			HeightRangePlacement.uniform(VerticalAnchor.absolute(spec.minY()), VerticalAnchor.absolute(spec.maxY())),
			BiomeFilter.biome()
		));
	}

	private static void forEachOre(BiConsumer<String, OreSpec> action) {
		IsotopiaData data = IsotopiaData.get();
		IsotopiaRegistry.get().materials().ores().keySet().forEach(id -> action.accept(id, data.require(id).ore().orElseThrow()));
	}
}
