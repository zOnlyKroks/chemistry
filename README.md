# Chemistry

Fabric and NeoForge mod for Minecraft 26.4 that adds the periodic table, isotopes, a lot of compounds and the machines to
work with them. All reactions are balanced, and the ones that aren't get rejected when loading.

Machines include reactors, an electrolyzer, distillation column, ore/isotope/air separators, crusher, press, heater,
cryocooler, gas turbine and solar panels. There are two multiblocks, a fission reactor (which can melt down) and a
particle accelerator. Radioactive items give you a dose while you carry them, lead plates help against that.

## Dependencies

- Fabric API (Fabric only)
- [Modonomicon](https://modrinth.com/mod/modonomicon) for the guide book (craft it from a book and a flint)
- Reliable Recipe Viewer (optional)

## Tooltips

Items show their chemical formula, similar to GregTech. Sand is `SiO₂`, redstone is `HgS` and so on. Wood, food and
rocks are approximations, and stuff like netherrack is made up.

Settings in `config/chemistry/config.json`:

| Setting | Default | |
| --- | --- | --- |
| `tooltips.showFormulas` | `true` | show the formula |
| `tooltips.showMolarMass` | `true` | show the molar mass in g/mol |
| `tooltips.onlyWithAdvancedTooltips` | `false` | only show it with F3+H |

## Commands

```
/chemistry substance estradiol
/chemistry reaction glass_melting
/chemistry uses estrone
/chemistry held
```

These only print info, so everyone can use them.

## Vanilla items

Some reactions output vanilla items: glass, diamond, emerald, quartz, amethyst, lapis, calcite, dripstone, concrete,
gunpowder, bone meal, clay, terracotta, obsidian, slime, oxidized copper, coal and ice. Redstone, glowstone, dyes and a
few others can be crafted from the mod's materials. The recipes are in the guide book or your recipe viewer.

## Cooling

The cryocooler cools whatever it touches, down to 20 K. It gets a lot more expensive the colder you go: around 270 K is
cheap, at 20 K you pay about 50 times the heat you remove. You need it for ice, dry ice and methane hydrate. Ice and
dry ice absorb heat when they melt or sublimate, so they also work as coolant.

## Custom reactions and formulas

You can add or change reactions and formulas with a datapack or the config folder, `/reload` picks them up.

Reactions go in `data/<namespace>/chemistry/reactions/` or `config/chemistry/reactions/`. Using an existing id replaces
that reaction, `{"id": "...", "remove": true}` removes it. You can also list ids under `reactions.disabled` in the
config.

Formulas go in `data/<namespace>/chemistry/compositions/` or `config/chemistry/compositions/`:

```json
{"rules": [
  {"namespace": "examplemod", "match": "ruby(_block)?", "formula": "Al2O3 + Cr2O3"},
  {"namespace": "examplemod", "match": "polished_(.*)", "alias": "$1"}
]}
```

`match` is a regex for the item path and the first match wins. `formula` can also be a substance id, and an empty one
hides the line. `alias` uses the formula of another item.

## Building

```
./gradlew build --no-configuration-cache
./gradlew :fabric:runDatagen
./gradlew :fabric:runClientGameTest
./gradlew :neoforge:runGameTestServer
```

Use `--no-configuration-cache` for release jars, otherwise Loom leaves an entry out of the Fabric manifest. Datagen
writes to `common/src/main/generated`.

`runClientGameTest` starts a real client. It also fails if a vanilla item has no formula or a substance has no use.
`runGameTestServer` runs the NeoForge game tests.

## License

AGPL-3.0, see [LICENSE](LICENSE).
