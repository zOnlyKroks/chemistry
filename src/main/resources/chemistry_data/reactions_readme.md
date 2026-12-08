# Custom reactions

Put `.json` files in this folder (subfolders work too) to add, replace or remove reactions.
They are read when a world loads and on `/reload`. On a server only the server's folder counts:
players get the server's reactions when they join.

Datapacks can do the same with files under `data/<namespace>/chemistry/reactions/`.
Datapacks are applied first, then this folder, then `reactions.disabled` in `config/chemistry/config.json`.

## Format

A file holds one reaction, or an array of them:

```json
[
	{
		"id": "my_haber_process",
		"type": "thermal",
		"inputs": { "hydrogen": 3, "nitrogen": 1 },
		"outputs": { "ammonia": 1 },
		"temperature": 650,
		"max_temperature": 800,
		"min_pressure": 150,
		"catalyst": "iron"
	},
	{ "id": "water_electrolysis", "remove": true }
]
```

| Field | Required | Meaning |
|---|---|---|
| `id` | yes | Unique id. Using the id of an existing reaction replaces it. |
| `type` | yes | The machine: `thermal` (chemical/pressure reactor), `electrolysis`, `ore_separation`, `distillation`, `accelerator`, `isotope_separation`, `decay`, `fission`. |
| `inputs`, `outputs` | yes | Substance ids and amounts. One unit is one bucket of a fluid, or one item. |
| `temperature` | yes | Lowest temperature in kelvin. |
| `max_temperature` | no | Highest temperature in kelvin. No limit by default. |
| `min_pressure` | no | Lowest pressure in bar. 1 (ambient) by default; above 1 needs the pressure reactor. |
| `catalyst` | no | A substance id, or an array of them, that must be present but is not used up. |
| `remove` | no | `true` removes the reaction with this `id` instead. |

Substance ids are the names of the elements, isotopes and compounds, as in the item ids:
`dust_iron` is `iron`, `cell_hydrogen` is `hydrogen`, isotopes look like `uranium_235`.

Reactions are checked like the built-in ones: thermal and the other chemical reactions must balance
atom for atom, accelerator and fission reactions must conserve protons and nucleons, decay nucleons.
A reaction that fails is skipped, and the reason is logged.
