package de.zonlykroks.chemistry.registry;

import de.zonlykroks.chemistry.Chemistry;
import de.zonlykroks.chemistry.chem.ChemistryData;
import de.zonlykroks.chemistry.chem.Compound;
import de.zonlykroks.chemistry.chem.Element;
import de.zonlykroks.chemistry.chem.Isotope;
import de.zonlykroks.chemistry.chem.Substance;
import de.zonlykroks.chemistry.fluid.ChemFluid;
import de.zonlykroks.chemistry.fluid.FluidSet;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.PushReaction;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;

public final class MaterialRegistry {
	private final Map<MaterialForm, Map<String, Item>> items = new EnumMap<>(MaterialForm.class);
	private final Map<String, Block> ores = new LinkedHashMap<>();
	private final Map<String, FluidSet> fluids = new LinkedHashMap<>();
	private final Map<Fluid, String> substanceByFluid = new HashMap<>();
	private final Map<Item, String> substanceByDust = new HashMap<>();
	private final Map<Item, String> substanceByCell = new HashMap<>();
	private final Map<Item, String> substanceByItem = new HashMap<>();
	private final List<Block> oreBlocks = new ArrayList<>();

	MaterialRegistry() {
		for (MaterialForm form : MaterialForm.values()) {
			items.put(form, new LinkedHashMap<>());
		}
	}

	public Map<String, Item> items(MaterialForm form) {
		return items.get(form);
	}

	public Map<String, Block> ores() {
		return ores;
	}

	public Map<String, FluidSet> fluids() {
		return fluids;
	}

	List<Block> oreBlocks() {
		return oreBlocks;
	}

	public FluidVariant variant(String id) {
		return FluidVariant.of(fluids.get(id).fluid());
	}

	public Optional<String> substanceOfCell(Item item) {
		return Optional.ofNullable(substanceByCell.get(item));
	}

	public Optional<String> substanceOfItem(Item item) {
		return Optional.ofNullable(substanceByItem.get(item));
	}

	public Optional<String> substanceOf(Item item) {
		return Optional.ofNullable(substanceByDust.get(item));
	}

	public Optional<String> substanceOf(Fluid fluid) {
		return Optional.ofNullable(substanceByFluid.get(fluid));
	}

	public Optional<Item> itemFor(String id) {
		MaterialForm form = fluids.containsKey(id) ? MaterialForm.CELL : MaterialForm.DUST;
		return Optional.ofNullable(items.get(form).get(id));
	}

	void register() {
		ChemistryData data = ChemistryData.get();
		Stream.<Substance>concat(data.elements().stream().filter(Element::metal), data.compounds().stream().filter(Compound::alloy)).forEach(metal -> {
			registerItem(MaterialForm.INGOT, metal);
			registerItem(MaterialForm.PLATE, metal);
		});
		Stream.concat(data.elements().stream(), data.compounds().stream()).forEach(substance -> {
			substance.ore().ifPresent(_ -> registerOre(substance));
			registerSubstance(substance);
		});
		data.isotopes().forEach(this::registerSubstance);
	}

	private void registerSubstance(Substance substance) {
		boolean fluid = substance.state().isFluid();
		if (fluid) {
			registerFluid(substance);
		}
		boolean metal = substance instanceof Element element && element.metal() || substance instanceof Isotope isotope && isotope.metal();
		if (!fluid || metal) {
			registerItem(MaterialForm.DUST, substance);
		}
	}

	private void registerItem(MaterialForm form, Substance substance) {
		Item item = Registrar.item(form.prefix() + "_" + substance.id(), Item::new, new Item.Properties());
		items.get(form).put(substance.id(), item);
		substanceByItem.put(item, substance.id());
		if (form == MaterialForm.DUST) {
			substanceByDust.put(item, substance.id());
		}
	}

	private void registerOre(Substance substance) {
		Block block = Registrar.block("ore_" + substance.id(), Block::new, BlockBehaviour.Properties.of()
			.strength(3.0F, 3.0F)
			.requiresCorrectToolForDrops()
			.sound(BlockSoundSets.STONE));
		ores.put(substance.id(), block);
		oreBlocks.add(block);
		items.get(MaterialForm.ORE).put(substance.id(), block.asItem());
	}

	private void registerFluid(Substance substance) {
		FluidSet set = new FluidSet();
		String id = substance.id();

		String cellId = MaterialForm.CELL.prefix() + "_" + id;
		FlowingFluid fluid = Registry.register(BuiltInRegistries.FLUID, Chemistry.id(id), new ChemFluid(set, Fluid.Properties.of()
			.bucketItem(Registrar.key(Registries.ITEM, cellId))
			.soundEvent(SoundEvents.BUCKET_FILL)
			.explosionResistance(100.0F)));
		set.bindFluid(fluid);
		// Before 26.4 the flowing state was its own fluid: keep worlds with scheduled ticks of it loading.
		BuiltInRegistries.FLUID.addAlias(Chemistry.id("flowing_" + id), Chemistry.id(id));

		ResourceKey<Block> blockKey = Registrar.key(Registries.BLOCK, id);
		Block block = Registry.register(BuiltInRegistries.BLOCK, blockKey, new LiquidBlock(fluid, BlockBehaviour.Properties.of()
			.replaceable()
			.noCollision()
			.strength(100.0F)
			.pushReaction(PushReaction.POPPED)
			.noLootTable()
			.liquid()
			.noSound()
			.setId(blockKey)));
		set.bindBlock(block);

		Item cell = Registrar.item(cellId, properties -> new BucketItem(fluid, properties),
			new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1));
		set.bindContainer(cell);

		items.get(MaterialForm.CELL).put(id, cell);
		substanceByCell.put(cell, id);
		substanceByItem.put(cell, id);
		fluids.put(id, set);
		substanceByFluid.put(fluid, id);
	}
}
