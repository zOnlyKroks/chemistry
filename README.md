# Chemistry

Chemistry in your favourite block game, for Minecraft 26.4 on Fabric. Every element, hundreds of isotopes and
compounds, and over 700 reactions that are balanced atom by atom. Mine ores, separate, react and electrolyse them,
run a particle accelerator or a nuclear reactor, and keep an eye on your radiation dose.

## What is in it

- **The periodic table.** All 118 elements, their isotopes with natural abundances and half-lives, and the compounds
  built from them. Molar masses are worked out from the isotope table rather than typed in.
- **Reactions that balance.** Every reaction conserves atoms, and nuclear ones conserve protons and nucleons too. A
  reaction that does not balance is refused at load with the reason, so a broken datapack cannot slip through.
- **Heat that follows from the data.** Formation enthalpies decide whether a reaction warms or cools its vessel, and
  a substance that boils switches to its gas-phase enthalpy.
- **Machines.** Reactors, an electrolyzer, distillation column, ore and isotope separators, a crusher and press, an
  air separator, condenser, tanks, pipes and cables, a gas turbine and solar panels.
- **Multiblocks.** A nuclear reactor with fuel rods, control rods and a real meltdown, and a particle accelerator
  ring for transmutation.
- **Radiation.** Radioactive items in your inventory give you a dose, and lead plates shield it.

## Chemical compositions on tooltips

Every item in the game carries its chemical composition, GregTech style: sand reads `SiO₂`, redstone reads `HgS`,
and a music disc reads `C₂H₃Cl`. Our own dusts, cells, ingots and ores show the substance they are made of, and all
1686 vanilla items are covered by the rules in `chemistry_data/vanilla_compositions.json`. Items that are not matter,
like air and command blocks, deliberately show nothing.

Where real chemistry exists the real formula is used, including the weathering stages of copper and the actual
pigments behind the dyes. Rocks, wood and food are reasonable approximations, built from cellulose, protein and
chitin. A handful of items that do not exist outside the game, such as netherrack, have invented formulas.

Three settings in `config/chemistry/config.json` control the line:

| Setting | Default | What it does |
| --- | --- | --- |
| `tooltips.showFormulas` | `true` | Show the composition at all |
| `tooltips.showMolarMass` | `true` | Add the molar mass in g/mol |
| `tooltips.onlyWithAdvancedTooltips` | `false` | Only show it while F3+H is on |

When a Minecraft update adds items that no rule covers, the game says so in the log at startup instead of leaving
them blank.

## The `/chemistry` command

Read-only, available to everyone, and it reflects whatever is actually loaded:

```
/chemistry substance estradiol    formula, state, molar mass, enthalpy, boiling point, abundance, half-life
/chemistry reaction glass_melting the balanced equation, machine, temperature window, pressure, catalysts, heat
/chemistry uses estrone           every reaction that makes or consumes it
/chemistry held                   the composition of the item in your hand
```

## Making vanilla blocks

Reactions can produce ordinary Minecraft items, so the chemistry feeds back into the world:

| Product | How |
| --- | --- |
| Glass | Soda ash, limestone and silica melted at 1700 K |
| Diamond | Carbon at 250 bar over an iron-nickel catalyst, as in real HPHT synthesis |
| Quartz, amethyst | Silica grown hydrothermally under pressure, amethyst with an iron oxide trace |
| Calcite, dripstone | Slaked lime carbonating in air |
| Concrete | Cement hydration from tricalcium silicate |
| Gunpowder | Saltpetre, charcoal and sulfur |
| Bone meal | Apatite converted to hydroxyapatite |
| Clay, terracotta | Kaolinite synthesised, then fired |
| Obsidian | Silica, magnesia and iron oxide fused at 1500 K |
| Slime | A borate crosslinked polymer, the way borax slime works |
| Oxidized copper | Copper, water and carbon dioxide weathering to patina |
| Coal | Methane pyrolysis, which also yields hydrogen |

There is also a full route to estradiol, from plant sterol through androstenedione and estrone, following the
industrial sterol pathway.

## Making it your own

Nothing above is hardcoded. Drop JSON into a datapack or into the config folder and it is picked up on `/reload`:

- **Reactions**: `data/<namespace>/chemistry/reactions/*.json` or `config/chemistry/reactions/`. Reusing an id
  replaces that reaction, and `{"id": "...", "remove": true}` deletes one. `reactions.disabled` in the config
  switches reactions off by id.
- **Compositions**: `data/<namespace>/chemistry/compositions/*.json` or `config/chemistry/compositions/`. These win
  over the bundled rules, which is how another mod's items get a formula.

A composition rule matches an item path with a regex and gives either a formula or an alias to another item:

```json
{"rules": [
  {"namespace": "examplemod", "match": "ruby(_block)?", "formula": "Al2O3 + Cr2O3"},
  {"namespace": "examplemod", "match": "polished_(.*)", "alias": "$1"}
]}
```

The first rule that matches wins, a formula that names a substance id is replaced by that substance's formula, and
an empty formula means the item shows no line.

## Building

```
./gradlew build              # the mod jar, in build/libs
./gradlew runDatagen         # regenerate models, recipes, tags and lang
./gradlew runClientGameTest  # start a real client and run the tests
```

The game tests check reaction loading and overrides, that every vanilla item has a composition, and that reactions
really do run in the engine and produce what they claim.

## Licence

AGPL-3.0. See [LICENSE](LICENSE).
