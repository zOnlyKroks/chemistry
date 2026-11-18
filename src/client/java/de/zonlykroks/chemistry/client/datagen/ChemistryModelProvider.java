package de.zonlykroks.chemistry.client.datagen;

import de.zonlykroks.chemistry.Chemistry;
import de.zonlykroks.chemistry.block.conduit.ConduitBlock;
import de.zonlykroks.chemistry.block.conduit.ConduitMode;
import de.zonlykroks.chemistry.chem.ChemistryData;
import de.zonlykroks.chemistry.registry.ChemistryRegistry;
import de.zonlykroks.chemistry.registry.MaterialForm;

import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.MultiVariant;
import net.minecraft.client.data.models.blockstates.MultiPartGenerator;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.data.models.model.ModelTemplate;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.client.data.models.model.TextureSlot;
import net.minecraft.client.renderer.block.dispatch.VariantMutator;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import org.jspecify.annotations.NonNull;

public class ChemistryModelProvider extends FabricModelProvider {
	public ChemistryModelProvider(FabricPackOutput output) {
		super(output);
	}

	@Override
	public void generateBlockStateModels(BlockModelGenerators generators) {
		ChemistryRegistry registry = ChemistryRegistry.get();
		registry.simpleBlocks().forEach(generators::createTrivialCube);
		registry.machines().conduits().forEach(conduit -> createConduit(generators, conduit.id(), conduit.block()));
		registry.materials().fluids().values().forEach(set -> generators.createNonTemplateModelBlock(set.block(), Blocks.WATER));
	}

	@Override
	public void generateItemModels(@NonNull ItemModelGenerators generators) {
		ChemistryData data = ChemistryData.get();
		ChemistryRegistry registry = ChemistryRegistry.get();
		generators.generateFlatItem(registry.tools().mortar(), ModelTemplates.FLAT_ITEM);
		generators.generateFlatItem(registry.tools().wrench(), ModelTemplates.FLAT_ITEM);
		generators.generateFlatItem(registry.tools().geiger(), ModelTemplates.FLAT_ITEM);
		ModelTemplate handheld = new ModelTemplate(Optional.of(Identifier.withDefaultNamespace("item/handheld")), Optional.empty(), TextureSlot.LAYER0, TextureSlot.LAYER1);
		registry.tools().tools().forEach((alloy, kinds) -> kinds.forEach((kind, item) -> {
			TextureMapping layers = new TextureMapping()
				.put(TextureSlot.LAYER0, new Material(Chemistry.id("item/tool_" + kind.path() + "_handle")))
				.put(TextureSlot.LAYER1, new Material(Chemistry.id("item/tool_" + kind.path() + "_head")));
			Identifier model = handheld.create(item, layers, generators.modelOutput);
			generators.itemModelOutput.accept(item, ItemModelUtils.tintedModel(model, ItemModelUtils.constantTint(-1), ItemModelUtils.constantTint(data.require(alloy).argb())));
		}));
		for (MaterialForm form : MaterialForm.values()) {
			if (form == MaterialForm.ORE) {
				continue;
			}
			Material base = new Material(Chemistry.id("item/" + form.prefix()));
			registry.materials().items(form).forEach((id, item) -> {
				Identifier model = ModelTemplates.FLAT_ITEM.create(item, new TextureMapping().put(TextureSlot.LAYER0, base), generators.modelOutput);
				int color = data.require(id).argb();
				generators.itemModelOutput.accept(item, ItemModelUtils.tintedModel(model, ItemModelUtils.constantTint(color)));
			});
		}
	}

	private static ModelTemplate blockTemplate(String name) {
		return new ModelTemplate(Optional.of(Chemistry.id("block/" + name)), Optional.empty(), TextureSlot.TEXTURE);
	}

	private static TextureMapping texture(String name) {
		return new TextureMapping().put(TextureSlot.TEXTURE, new Material(Chemistry.id("block/" + name)));
	}

	private static void createConduit(BlockModelGenerators generators, String id, Block conduit) {
		Identifier core = blockTemplate("template_tube_core").create(Chemistry.id("block/" + id + "_core"), texture(id), generators.modelOutput);
		Map<ConduitMode, MultiVariant> arms = new EnumMap<>(ConduitMode.class);
		arms.put(ConduitMode.CONNECT, armModel(generators, id, id, "connect"));
		arms.put(ConduitMode.EXTRACT, armModel(generators, id, "conduit_extract", "extract"));
		arms.put(ConduitMode.INSERT, armModel(generators, id, "conduit_insert", "insert"));

		Map<Direction, VariantMutator> rotations = new EnumMap<>(Direction.class);
		rotations.put(Direction.EAST, BlockModelGenerators.Y_ROT_90);
		rotations.put(Direction.SOUTH, BlockModelGenerators.Y_ROT_180);
		rotations.put(Direction.WEST, BlockModelGenerators.Y_ROT_270);
		rotations.put(Direction.UP, BlockModelGenerators.X_ROT_270);
		rotations.put(Direction.DOWN, BlockModelGenerators.X_ROT_90);

		MultiPartGenerator generator = MultiPartGenerator.multiPart(conduit).with(BlockModelGenerators.plainVariant(core));
		for (Direction direction : Direction.values()) {
			for (Map.Entry<ConduitMode, MultiVariant> arm : arms.entrySet()) {
				MultiVariant variant = rotations.containsKey(direction) ? arm.getValue().with(rotations.get(direction)) : arm.getValue();
				generator.with(BlockModelGenerators.condition().term(ConduitBlock.FACE_PROPERTIES.get(direction), arm.getKey()), variant);
			}
		}
		generators.blockStateOutput.accept(generator);

		Identifier item = blockTemplate("template_tube_straight").create(Chemistry.id("item/" + id), texture(id), generators.modelOutput);
		generators.registerSimpleItemModel(conduit, item);
	}

	private static MultiVariant armModel(BlockModelGenerators generators, String id, String texture, String mode) {
		return BlockModelGenerators.plainVariant(blockTemplate("template_tube_arm").create(Chemistry.id("block/" + id + "_arm_" + mode), texture(texture), generators.modelOutput));
	}
}
