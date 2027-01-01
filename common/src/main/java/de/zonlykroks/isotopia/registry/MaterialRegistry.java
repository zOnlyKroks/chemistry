package de.zonlykroks.isotopia.registry;

import de.zonlykroks.isotopia.Isotopia;
import de.zonlykroks.isotopia.chem.Compound;
import de.zonlykroks.isotopia.chem.Element;
import de.zonlykroks.isotopia.chem.Isotope;
import de.zonlykroks.isotopia.chem.IsotopiaData;
import de.zonlykroks.isotopia.chem.Substance;
import de.zonlykroks.isotopia.fluid.ChemFluid;
import de.zonlykroks.isotopia.fluid.FluidSet;
import de.zonlykroks.kroklib.platform.Loader;
import de.zonlykroks.kroklib.transfer.FluidVariant;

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
import net.minecraft.resources.Identifier;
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

public final class MaterialRegistry {
	private final Map<MaterialForm, Map<String, Item>> items = new EnumMap<>(MaterialForm.class);
	private final Map<String, Block> ores = new LinkedHashMap<>();
	private final Map<String, FluidSet> fluids = new LinkedHashMap<>();
	private final Map<Fluid, String> substanceByFluid = new HashMap<>();
	private final Map<Item, String> substanceByDust = new HashMap<>();
	private final Map<Item, String> substanceByCell = new HashMap<>();
	private final Map<Item, String> substanceByItem = new HashMap<>();
	private final Map<Item, String> substanceByOre = new HashMap<>();
	private final Map<String, Item> vanillaItems = new HashMap<>();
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

	// also covers ores and vanilla items
	public Optional<String> substanceForDisplay(Item item) {
		return Optional.ofNullable(substanceByItem.getOrDefault(item, substanceByOre.get(item)));
	}

	public Optional<String> substanceOf(Item item) {
		return Optional.ofNullable(substanceByDust.get(item));
	}

	public Optional<String> substanceOf(Fluid fluid) {
		return Optional.ofNullable(substanceByFluid.get(fluid));
	}

	public Optional<Item> itemFor(String id) {
		MaterialForm form = fluids.containsKey(id) ? MaterialForm.CELL : MaterialForm.DUST;
		return Optional.ofNullable(items.get(form).get(id)).or(() -> Optional.ofNullable(vanillaItems.get(id)));
	}

	void register() {
		IsotopiaData data = IsotopiaData.get();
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
		if (substance instanceof Compound compound && compound.item().isPresent()) {
			bindVanilla(compound);
			return;
		}
		boolean fluid = substance.state().isFluid();
		if (fluid) {
			registerFluid(substance);
		}
		boolean metal = substance instanceof Element element && element.metal() || substance instanceof Isotope isotope && isotope.metal();
		if (!fluid || metal) {
			registerItem(MaterialForm.DUST, substance);
		}
	}

	// Compounds with an "item" use that instead of their own dust. Fail early on typos and duplicates.
	private void bindVanilla(Compound compound) {
		Identifier key = Identifier.parse(compound.item().orElseThrow());
		Item item = BuiltInRegistries.ITEM.getValue(key);
		if (item == Items.AIR) {
			throw new IllegalStateException("Compound " + compound.id() + " is bound to unknown item " + key);
		}
		if (compound.state().isFluid()) {
			throw new IllegalStateException("Compound " + compound.id() + " is bound to " + key + ", which only works for a solid");
		}
		if (compound.alloy()) {
			throw new IllegalStateException("Compound " + compound.id() + " is an alloy, so it cannot be bound to " + key);
		}
		String taken = substanceByItem.get(item);
		if (taken != null) {
			throw new IllegalStateException("Both " + taken + " and " + compound.id() + " are bound to " + key);
		}
		vanillaItems.put(compound.id(), item);
		substanceByDust.put(item, compound.id());
		substanceByItem.put(item, compound.id());
	}

	private void registerItem(MaterialForm form, Substance substance) {
		Item item = IsotopiaRegistry.REGISTRAR.item(form.prefix() + "_" + substance.id(), Item::new, new Item.Properties());
		items.get(form).put(substance.id(), item);
		substanceByItem.put(item, substance.id());
		if (form == MaterialForm.DUST) {
			substanceByDust.put(item, substance.id());
		}
	}

	private void registerOre(Substance substance) {
		Block block = IsotopiaRegistry.REGISTRAR.block("ore_" + substance.id(), Block::new, BlockBehaviour.Properties.of()
			.strength(3.0F, 3.0F)
			.requiresCorrectToolForDrops()
			.sound(BlockSoundSets.STONE));
		ores.put(substance.id(), block);
		oreBlocks.add(block);
		items.get(MaterialForm.ORE).put(substance.id(), block.asItem());
		substanceByOre.put(block.asItem(), substance.id());
	}

	private void registerFluid(Substance substance) {
		FluidSet set = new FluidSet();
		String id = substance.id();

		String cellId = MaterialForm.CELL.prefix() + "_" + id;
		FlowingFluid fluid = Registry.register(BuiltInRegistries.FLUID, Isotopia.id(id), new ChemFluid(set, Fluid.Properties.of()
			.bucketItem(IsotopiaRegistry.REGISTRAR.key(Registries.ITEM, cellId))
			.soundEvent(SoundEvents.BUCKET_FILL)
			.explosionResistance(100.0F)));
		set.bindFluid(fluid);
		// old worlds still have flowing_* ids from before 26.4
		Loader.get().addAlias(BuiltInRegistries.FLUID, Isotopia.id("flowing_" + id), Isotopia.id(id));

		ResourceKey<Block> blockKey = IsotopiaRegistry.REGISTRAR.key(Registries.BLOCK, id);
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

		Item cell = IsotopiaRegistry.REGISTRAR.item(cellId, properties -> new BucketItem(fluid, properties),
			new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1));
		set.bindContainer(cell);

		items.get(MaterialForm.CELL).put(id, cell);
		substanceByCell.put(cell, id);
		substanceByItem.put(cell, id);
		fluids.put(id, set);
		substanceByFluid.put(fluid, id);
	}
}
