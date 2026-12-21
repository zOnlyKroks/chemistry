package de.zonlykroks.chemistry.client.datagen;

import de.zonlykroks.chemistry.Chemistry;
import de.zonlykroks.chemistry.recipe.CrushingRecipes;
import de.zonlykroks.chemistry.registry.ChemistryRegistry;
import de.zonlykroks.chemistry.registry.MaterialForm;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;

import org.jspecify.annotations.NonNull;

import net.minecraft.advancements.Advancement;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.ItemLike;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;

public class ChemistryRecipeProvider extends FabricRecipeProvider {
	private record Part(ItemLike item, int count) {
	}

	public ChemistryRecipeProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
		super(output, registries);
	}

	@Override
	protected @NonNull RecipeProvider createRecipeProvider(HolderLookup.@NonNull Provider registries, @NonNull BootstrapContext<Recipe<?>> recipes, @NonNull BootstrapContext<Advancement> advancements) {
		return new RecipeProvider(recipes, advancements) {
			private final ChemistryRegistry registry = ChemistryRegistry.get();

			private ResourceKey<Recipe<?>> key(String name) {
				return ResourceKey.create(Registries.RECIPE, Chemistry.id(name));
			}

			private void smelt(String id, Item input, Item ingot, float experience) {
				oreSmelting(List.of(input), RecipeCategory.MISC, CookingBookCategory.MISC, ingot, experience, 200, "chemistry_ingot");
			}

			private void crush(String name, ItemLike input, Item result, int count) {
				shapeless(RecipeCategory.MISC, result, count)
					.requires(registry.tools().mortar())
					.requires(input)
					.unlockedBy("has_mortar", has(registry.tools().mortar()))
					.save(output, key("crushing_" + name));
			}

			private Item dust(String id) {
				return Objects.requireNonNull(registry.materials().items(MaterialForm.DUST).get(id), id);
			}

			private void bridge(String name, ItemLike result, int count, Part... parts) {
				var builder = shapeless(RecipeCategory.MISC, result, count);
				for (Part part : parts) {
					builder.requires(part.item(), part.count());
				}
				builder.unlockedBy("has_" + name, has(parts[0].item())).save(output, key("bridge_" + name));
			}

			private Part part(ItemLike item, int count) {
				return new Part(item, count);
			}

			private Item ingot(String id) {
				return Objects.requireNonNull(registry.materials().items(MaterialForm.INGOT).get(id), id);
			}

			private Item plate(String id) {
				return Objects.requireNonNull(registry.materials().items(MaterialForm.PLATE).get(id), id);
			}

			private void craft(String name, ItemLike result, int count, String[] rows, Object... keys) {
				ShapedRecipeBuilder builder = shaped(RecipeCategory.MISC, result, count);
				for (String row : rows) {
					builder.pattern(row);
				}
				for (int i = 0; i < keys.length; i += 2) {
					builder.define((Character) keys[i], (ItemLike) keys[i + 1]);
				}
				builder.unlockedBy("has_" + name, has((ItemLike) keys[1])).save(output, key(name));
			}

			private void conduit(ItemLike result, int count, Item plate, String... rows) {
				ShapedRecipeBuilder builder = shaped(RecipeCategory.MISC, result, count);
				for (String row : rows) {
					builder.pattern(row);
				}
				builder.define('P', plate).unlockedBy("has_plate", has(plate)).save(output);
			}

			private void machine(ItemLike result, String top, String middle, String bottom, Object... keys) {
				Item plate = registry.materials().items(MaterialForm.PLATE).get("iron");
				ShapedRecipeBuilder builder = shaped(RecipeCategory.MISC, result).pattern(top).pattern(middle).pattern(bottom).define('P', plate);
				for (int i = 0; i < keys.length; i += 2) {
					builder.define((Character) keys[i], (ItemLike) keys[i + 1]);
				}
				builder.unlockedBy("has_iron_plate", has(plate)).save(output);
			}

			private void buildAlloysAndTools() {
				bridge("alloy_bronze", ingot("bronze"), 8, part(ingot("copper"), 7), part(ingot("tin"), 1));
				bridge("alloy_steel", ingot("steel"), 8, part(ingot("iron"), 8), part(dust("carbon"), 1));
				bridge("alloy_stainless_steel", ingot("stainless_steel"), 9, part(ingot("iron"), 6), part(ingot("chromium"), 2), part(ingot("nickel"), 1));
				registry.tools().tools().forEach((alloy, kinds) -> kinds.forEach((kind, tool) -> craft(alloy + "_" + kind.path(), tool, 1, switch (kind) {
					case PICKAXE -> new String[] {"III", " S ", " S "};
					case AXE -> new String[] {"II", "IS", " S"};
					case SHOVEL -> new String[] {"I", "S", "S"};
					case HOE -> new String[] {"II", " S", " S"};
					case SWORD -> new String[] {"I", "I", "S"};
				}, 'I', ingot(alloy), 'S', Items.STICK)));
			}

			private void buildPlateGear() {
				Item iron = plate("iron");
				craft("plate_bucket", Items.BUCKET, 1, new String[] {"P P", " P "}, 'P', iron);
				craft("plate_shears", Items.SHEARS, 1, new String[] {" P", "P "}, 'P', iron);
				craft("plate_rail", Items.RAIL, 16, new String[] {"P P", "PSP", "P P"}, 'P', iron, 'S', Items.STICK);
				craft("plate_minecart", Items.MINECART, 1, new String[] {"P P", "PPP"}, 'P', iron);
				craft("plate_hopper", Items.HOPPER, 1, new String[] {"P P", "PCP", " P "}, 'P', iron, 'C', Items.CHEST);
				craft("plate_cauldron", Items.CAULDRON, 1, new String[] {"P P", "P P", "PPP"}, 'P', iron);
				craft("plate_iron_door", Items.IRON_DOOR, 3, new String[] {"PP", "PP", "PP"}, 'P', iron);
				craft("plate_iron_trapdoor", Items.IRON_TRAPDOOR, 1, new String[] {"PP", "PP"}, 'P', iron);
				craft("plate_iron_bars", Items.IRON_BARS, 16, new String[] {"PPP", "PPP"}, 'P', iron);
				craft("plate_compass", Items.COMPASS, 1, new String[] {" P ", "PRP", " P "}, 'P', iron, 'R', Items.REDSTONE);
				craft("plate_clock", Items.CLOCK, 1, new String[] {" P ", "PRP", " P "}, 'P', plate("gold"), 'R', Items.REDSTONE);
				craft("plate_lightning_rod", Items.LIGHTNING_ROD.weathering().unaffected(), 1, new String[] {"P", "P", "P"}, 'P', plate("copper"));
				craft("plate_spyglass", Items.SPYGLASS, 1, new String[] {"A", "P", "P"}, 'A', Items.AMETHYST_SHARD, 'P', plate("copper"));
			}

			private void buildVanillaBridges() {
				bridge("soda_lime_glass", Items.GLASS, 6, part(dust("sodium_carbonate"), 1), part(dust("calcium_carbonate"), 1), part(dust("silicon_dioxide"), 4));
				bridge("anfo_tnt", Items.TNT, 1, part(dust("ammonium_nitrate"), 5), part(dust("carbon"), 1));
				bridge("pigment_umber_brown", Items.DYE.brown(), 2, part(dust("iron_iii_oxide"), 1), part(dust("manganese_dioxide"), 1));
				bridge("pigment_chrome_yellow", Items.DYE.yellow(), 2, part(dust("lead_chromate"), 1));
				bridge("pigment_chrome_orange", Items.DYE.orange(), 2, part(dust("basic_lead_chromate"), 1));
				bridge("pigment_gray", Items.DYE.gray(), 2, part(dust("carbon"), 1), part(dust("titanium_dioxide"), 1));
				bridge("pigment_light_gray", Items.DYE.lightGray(), 4, part(dust("carbon"), 1), part(dust("titanium_dioxide"), 3));
				bridge("npk_fertilizer", Items.BONE_MEAL, 8, part(dust("ammonium_nitrate"), 1), part(dust("monoammonium_phosphate"), 1), part(dust("potassium_chloride"), 1));
				bridge("urea_fertilizer", Items.BONE_MEAL, 4, part(dust("urea"), 1));
				bridge("dap_fertilizer", Items.BONE_MEAL, 5, part(dust("diammonium_phosphate"), 1));
				bridge("ammonium_sulfate_fertilizer", Items.BONE_MEAL, 3, part(dust("ammonium_sulfate"), 1));
				bridge("calcium_nitrate_fertilizer", Items.BONE_MEAL, 3, part(dust("calcium_nitrate"), 1));
				bridge("black_powder", Items.GUNPOWDER, 4, part(dust("potassium_nitrate"), 3), part(dust("sulfur"), 1), part(dust("carbon"), 2));
				bridge("pigment_titanium_white", Items.DYE.white(), 2, part(dust("titanium_dioxide"), 1));
				bridge("pigment_zinc_white", Items.DYE.white(), 2, part(dust("zinc_oxide"), 1));
				bridge("pigment_chromium_green", Items.DYE.green(), 2, part(dust("chromium_iii_oxide"), 1));
				bridge("pigment_iron_oxide_red", Items.DYE.red(), 2, part(dust("iron_iii_oxide"), 1));
				bridge("pigment_carbon_black", Items.DYE.black(), 2, part(dust("carbon"), 1));
				bridge("pigment_sulfur_yellow", Items.DYE.yellow(), 2, part(dust("sulfur"), 1));
				bridge("pigment_copper_blue", Items.DYE.blue(), 2, part(dust("copper_sulfate"), 1));
				bridge("portland_cement_concrete", Items.CONCRETE_POWDER.white(), 8, part(dust("tricalcium_silicate"), 1), part(Items.SAND, 4), part(Items.GRAVEL, 4));
				bridge("bleach_white_dye", Items.DYE.white(), 2, part(dust("sodium_hypochlorite"), 1));
				bridge("sulfate_glass", Items.GLASS, 4, part(dust("sodium_sulfate"), 1), part(dust("silicon_dioxide"), 4), part(dust("carbon"), 1));
				bridge("waterglass_glass", Items.GLASS, 2, part(dust("sodium_silicate"), 1), part(dust("calcium_carbonate"), 1));
				bridge("gypsum_fertilizer", Items.BONE_MEAL, 2, part(dust("calcium_sulfate"), 1));
				bridge("potash_fertilizer", Items.BONE_MEAL, 4, part(dust("potassium_sulfate"), 1));
				bridge("polyethylene_string", Items.STRING, 4, part(dust("polyethylene"), 1));
				bridge("pvc_leather", Items.LEATHER, 1, part(dust("polyvinyl_chloride"), 2));
				// crusher does the reverse
				bridge("vermilion_redstone", Items.REDSTONE, 1, part(dust("cinnabar"), 1));
				// ZnS phosphor, activated with copper, radium or promethium
				bridge("copper_phosphor_glowstone", Items.GLOWSTONE_DUST, 4, part(dust("sphalerite"), 4), part(dust("copper"), 1));
				bridge("radium_paint_glowstone", Items.GLOWSTONE_DUST, 8, part(dust("sphalerite"), 8), part(dust("radium"), 1));
				bridge("promethium_paint_glowstone", Items.GLOWSTONE_DUST, 8, part(dust("sphalerite"), 8), part(dust("promethium"), 1));
				bridge("sucrose_sugar", Items.SUGAR, 1, part(dust("sucrose"), 1));
				bridge("chert_flint", Items.FLINT, 1, part(dust("silicon_dioxide"), 2));
				craft("bronze_bell", Items.BELL, 1, new String[] {"PPP", "P P", "P P"}, 'P', plate("bronze"));
				craft("stainless_steel_shears", Items.SHEARS, 1, new String[] {" P", "P "}, 'P', plate("stainless_steel"));
				bridgeIngots("iron", Items.IRON_INGOT);
				bridgeIngots("copper", Items.COPPER_INGOT);
				bridgeIngots("gold", Items.GOLD_INGOT);
			}

			private void bridgeIngots(String element, Item vanilla) {
				Item chemistry = registry.materials().items(MaterialForm.INGOT).get(element);
				bridge(element + "_ingot_to_vanilla", vanilla, 1, part(chemistry, 1));
				bridge(element + "_ingot_from_vanilla", chemistry, 1, part(vanilla, 1));
			}

			@Override
			public void buildRecipes() {
				Item ingotIron = registry.materials().items(MaterialForm.INGOT).get("iron");
				registry.materials().items(MaterialForm.INGOT).forEach((id, ingot) -> {
					Item dust = registry.materials().items(MaterialForm.DUST).get(id);
					if (dust != null) {
						smelt(id, dust, ingot, 0.0F);
					}
					Item ore = registry.materials().items(MaterialForm.ORE).get(id);
					if (ore != null) {
						smelt(id, ore, ingot, 0.7F);
					}
				});

				shaped(RecipeCategory.TOOLS, registry.tools().mortar())
					.pattern(" F ")
					.pattern("C C")
					.pattern(" C ")
					.define('F', Items.FLINT)
					.define('C', Items.COBBLESTONE)
					.unlockedBy("has_flint", has(Items.FLINT))
					.save(output);

				CrushingRecipes.all().forEach(entry -> crush(entry.name(), entry.input(), entry.output(), entry.count()));

				Item waterCell = registry.materials().items(MaterialForm.CELL).get("water");
				shapeless(RecipeCategory.MISC, waterCell).requires(Items.WATER_BUCKET).unlockedBy("has_water_bucket", has(Items.WATER_BUCKET)).save(output, key("water_cell_from_bucket"));
				shapeless(RecipeCategory.MISC, Items.WATER_BUCKET).requires(waterCell).unlockedBy("has_water_cell", has(waterCell)).save(output, key("bucket_from_water_cell"));

				machine(registry.machines().reactor().block(), "PGP", "GFG", "PIP", 'G', Items.GLASS, 'F', Items.FURNACE, 'I', ingotIron);
				shaped(RecipeCategory.MISC, registry.machines().press().block())
					.pattern("ITI")
					.pattern("IBI")
					.pattern("III")
					.define('I', ingotIron)
					.define('T', Items.PISTON)
					.define('B', Items.IRON_BLOCK)
					.unlockedBy("has_iron_ingot", has(ingotIron))
					.save(output);
				machine(registry.machines().heater().block(), "PBP", "RDR", "PFP", 'B', Items.BLAZE_ROD, 'R', Items.REDSTONE, 'D', Items.DIAMOND, 'F', Items.BLAST_FURNACE);
				// roughly a Gifford-McMahon cooler
				machine(registry.machines().cryocooler().block(), "PCP", "TRT", "PCP", 'C', registry.materials().items(MaterialForm.PLATE).get("copper"), 'T', Items.PISTON, 'R', Items.REDSTONE_BLOCK);
				machine(registry.machines().crusher().block(), "PTP", "IFI", "PIP", 'T', Items.PISTON, 'F', Items.FURNACE, 'I', ingotIron);
				Item plateIron = registry.materials().items(MaterialForm.PLATE).get("iron");
				Item plateCopper = registry.materials().items(MaterialForm.PLATE).get("copper");
				Item pvc = dust("polyvinyl_chloride");
				Item polyethylene = dust("polyethylene");
				shaped(RecipeCategory.MISC, registry.machines().tube().block(), 8)
					.pattern("PPP")
					.pattern("V V")
					.pattern("PPP")
					.define('P', plateIron)
					.define('V', pvc)
					.unlockedBy("has_pvc", has(pvc))
					.save(output);
				conduit(registry.machines().heatPipe().block(), 8, plateCopper, "PPP", "   ", "PPP");
				conduit(registry.machines().cable().block(), 6, plateCopper, "PPP");
				shaped(RecipeCategory.MISC, registry.machines().pressureTube().block(), 4)
					.pattern("PPP")
					.pattern("PGP")
					.pattern("PPP")
					.define('P', plateIron)
					.define('G', Items.GLASS)
					.unlockedBy("has_iron_plate", has(plateIron))
					.save(output);
				shaped(RecipeCategory.MISC, registry.machines().itemPipe().block(), 4)
					.pattern("DPD")
					.pattern("PHP")
					.pattern("DPD")
					.define('P', plateIron)
					.define('D', polyethylene)
					.define('H', Items.HOPPER)
					.unlockedBy("has_polyethylene", has(polyethylene))
					.save(output);
				shaped(RecipeCategory.TOOLS, registry.tools().geiger())
					.pattern("PCP")
					.pattern("PRP")
					.pattern("PPP")
					.define('P', plateIron)
					.define('C', plateCopper)
					.define('R', Items.REDSTONE)
					.unlockedBy("has_iron_plate", has(plateIron))
					.save(output);
				shaped(RecipeCategory.TOOLS, registry.tools().wrench())
					.pattern("I I")
					.pattern(" P ")
					.pattern(" I ")
					.define('I', ingotIron)
					.define('P', plateIron)
					.unlockedBy("has_iron_plate", has(plateIron))
					.save(output);
				shaped(RecipeCategory.MISC, registry.machines().heatShunt().block())
					.pattern("C C")
					.pattern("CIC")
					.pattern("C C")
					.define('C', plateCopper)
					.define('I', ingotIron)
					.unlockedBy("has_copper_plate", has(plateCopper))
					.save(output);
				buildVanillaBridges();
				buildAlloysAndTools();
				buildPlateGear();
				machine(registry.machines().gasVent().block(), "PBP", "B B", "PPP", 'B', Items.IRON_BARS);
				machine(registry.machines().itemVoid().block(), "PPP", "PHP", "PLP", 'H', Items.HOPPER, 'L', Items.LAVA_BUCKET);
				Item plateLead = registry.materials().items(MaterialForm.PLATE).get("lead");
				Item acidCell = registry.materials().items(MaterialForm.CELL).get("sulfuric_acid");
				shaped(RecipeCategory.MISC, registry.machines().battery().block())
					.pattern("LLL")
					.pattern("LAL")
					.pattern("LLL")
					.define('L', plateLead)
					.define('A', acidCell)
					.unlockedBy("has_lead_plate", has(plateLead))
					.save(output);
				machine(registry.machines().pressureGenerator().block(), "PTP", "CRC", "PIP", 'T', Items.PISTON, 'C', plateCopper, 'R', Items.REDSTONE_BLOCK, 'I', ingotIron);
				machine(registry.machines().pressureReactor().block(), "PTP", "PRP", "PDP", 'T', Items.PISTON, 'R', registry.machines().reactor().block(), 'D', Items.DIAMOND);
				machine(registry.machines().gasTurbine().block(), "PTP", "CBC", "PIP", 'T', Items.PISTON, 'C', plateCopper, 'B', Items.BLAST_FURNACE, 'I', ingotIron);
				machine(registry.machines().solarPanel(), "GGG", "SSS", "CPC", 'G', Items.GLASS, 'S', registry.materials().items(MaterialForm.DUST).get("silicon"), 'C', plateCopper);
				machine(registry.machines().airSeparator().block(), "PGP", "HFH", "PIP", 'G', Items.GLASS, 'H', Items.HOPPER, 'F', Items.FURNACE, 'I', ingotIron);
				machine(registry.machines().electrolyzer().block(), "PCP", "GBG", "PIP", 'C', plateCopper, 'G', Items.GLASS, 'B', Items.BUCKET, 'I', ingotIron);
				machine(registry.machines().oreSeparator().block(), "PHP", "BCB", "PIP", 'H', Items.HOPPER, 'B', Items.IRON_BARS, 'C', Items.CAULDRON, 'I', ingotIron);
				machine(registry.machines().distillationColumn().block(), "PBP", "GCG", "PFP", 'B', Items.IRON_BARS, 'G', Items.GLASS, 'C', Items.CAULDRON, 'F', Items.FURNACE);
				Item plateSteel = registry.materials().items(MaterialForm.PLATE).get("steel");
				shaped(RecipeCategory.MISC, registry.machines().acceleratorTube().asItem(), 2)
					.pattern("SGS")
					.pattern("CRC")
					.pattern("SGS")
					.define('S', plateSteel)
					.define('G', Items.GLASS)
					.define('C', plateCopper)
					.define('R', Items.REDSTONE_BLOCK)
					.unlockedBy("has_steel_plate", has(plateSteel))
					.save(output);
				shaped(RecipeCategory.MISC, registry.machines().acceleratorMagnet().asItem(), 4)
					.pattern("CPC")
					.pattern("PRP")
					.pattern("CPC")
					.define('C', plateCopper)
					.define('P', plateIron)
					.define('R', Items.REDSTONE_BLOCK)
					.unlockedBy("has_copper_plate", has(plateCopper))
					.save(output);
				machine(registry.machines().isotopeSeparator().block(), "PMP", "CRC", "PDP", 'M', registry.machines().acceleratorMagnet(), 'C', plateCopper, 'R', Items.REDSTONE_BLOCK, 'D', Items.DIAMOND);
				Item plateLeadShield = registry.materials().items(MaterialForm.PLATE).get("lead");
				shaped(RecipeCategory.MISC, registry.machines().decayChamber().block())
					.pattern("LLL")
					.pattern("LGL")
					.pattern("LRL")
					.define('L', plateLeadShield)
					.define('G', Items.GLASS)
					.define('R', Items.REDSTONE_BLOCK)
					.unlockedBy("has_lead_plate", has(plateLeadShield))
					.save(output);
				Item plateSteelCore = registry.materials().items(MaterialForm.PLATE).get("steel");
				Item plateLeadCore = registry.materials().items(MaterialForm.PLATE).get("lead");
				Item ingotZirconium = registry.materials().items(MaterialForm.INGOT).get("zirconium");
				Item ingotCadmium = registry.materials().items(MaterialForm.INGOT).get("cadmium");
				shaped(RecipeCategory.MISC, registry.machines().reactorCasing().asItem(), 4)
					.pattern("SLS")
					.pattern("LBL")
					.pattern("SLS")
					.define('S', plateSteelCore)
					.define('L', plateLeadCore)
					.define('B', Items.IRON_BLOCK)
					.unlockedBy("has_steel_plate", has(plateSteelCore))
					.save(output);
				shapeless(RecipeCategory.MISC, registry.machines().reactorPort().asItem())
					.requires(registry.machines().reactorCasing().asItem())
					.requires(Items.HOPPER)
					.unlockedBy("has_casing", has(registry.machines().reactorCasing().asItem()))
					.save(output);
				shaped(RecipeCategory.MISC, registry.machines().fuelRod().asItem(), 2)
					.pattern("Z")
					.pattern("S")
					.pattern("Z")
					.define('Z', ingotZirconium)
					.define('S', plateSteelCore)
					.unlockedBy("has_zirconium", has(ingotZirconium))
					.save(output);
				shaped(RecipeCategory.MISC, registry.machines().controlRod().asItem(), 2)
					.pattern("C")
					.pattern("S")
					.pattern("C")
					.define('C', ingotCadmium)
					.define('S', plateSteelCore)
					.unlockedBy("has_cadmium", has(ingotCadmium))
					.save(output);
				shaped(RecipeCategory.MISC, registry.machines().nuclearReactor().block())
					.pattern("SLS")
					.pattern("FRF")
					.pattern("SDS")
					.define('S', plateSteelCore)
					.define('L', plateLeadCore)
					.define('F', registry.machines().fuelRod().asItem())
					.define('R', registry.machines().reactor().block())
					.define('D', Items.DIAMOND)
					.unlockedBy("has_fuel_rod", has(registry.machines().fuelRod().asItem()))
					.save(output);
				machine(registry.machines().waterPump().block(), "PTP", "BHB", "PIP", 'T', Items.PISTON, 'B', Items.BUCKET, 'H', Items.HOPPER, 'I', ingotIron);
				machine(registry.machines().condenser().block(), "PGP", "BCB", "PIP", 'G', Items.GLASS, 'B', Items.IRON_BARS, 'C', Items.CAULDRON, 'I', ingotIron);
				machine(registry.machines().fluidTank().block(), "PGP", "GBG", "PGP", 'G', Items.GLASS, 'B', Items.BUCKET);
				machine(registry.machines().particleAccelerator().block(), "PDP", "MRM", "PDP", 'D', Items.DIAMOND, 'M', registry.machines().acceleratorMagnet(), 'R', registry.machines().reactor().block());
			}
		};
	}

	@Override
	public @NonNull String getName() {
		return "Chemistry Recipes";
	}
}
