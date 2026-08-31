# KubeJS integration

Atomic Embers Decayed supports KubeJS `2001.6.5` on Minecraft 1.20.1. KubeJS
is optional; none of these scripts are required to run the mod.

## Centrifuge recipes

```js
ServerEvents.recipes(event => {
  event.recipes.atomicembers.centrifuge(
    Fluid.of('atomicembers:red_salt', 99),
    [Fluid.of('atomicembers:hot_red_salt', 100)],
    [Fluid.of('atomicembers:depleted_red_salt', 1)]
  ).duration(1200).priority(100)
})
```

## Radiation and fluid materials

Material definitions are rebuilt on every server data-pack reload. Script
definitions are applied after data-pack definitions, and later calls in the
same event override earlier calls for the same item or fluid.

```js
AtomicEmbersEvents.materials(event => {
  event.itemRadiation('example:uranium_dust', 0.025)
  event.itemRadiation('#forge:ingots/uranium', 0.01)

  event.fluidMaterial('example:reactor_fuel', {
    radiationPerBucket: 0.4,
    reactivity: 1.2,
    specificHeatCapacity: 0.8
  })
})
```

Selectors beginning with `#` refer to item or fluid tags. All numeric values
must be finite and non-negative. Fluid radiation is the amount released by a
full 1000 mB bucket; item radiation is the amount emitted by one item.

The same properties can be supplied by ordinary data packs under:

- `data/<namespace>/atomicembers/item_radiation/*.json`
- `data/<namespace>/atomicembers/fluid_materials/*.json`

```json
{
  "tag": "forge:ingots/uranium",
  "radiation_per_item": 0.01,
  "priority": 10
}
```

```json
{
  "fluid": "example:reactor_fuel",
  "radiation_per_bucket": 0.4,
  "reactivity": 1.2,
  "specific_heat_capacity": 0.8,
  "priority": 10
}
```

Each JSON must contain exactly one `item`/`fluid` or `tag` selector. Higher
priority definitions are applied later; equal priority definitions are ordered
by their resource ID. Exact and tag definitions share this deterministic order.

## Reactor fuels

A reactor fuel needs both a heating recipe and reactor material properties.
Heating recipes are continuous 1:1 conversions: their amounts control JEI
display only and must be equal.

```js
ServerEvents.recipes(event => {
  event.recipes.atomicembers.reactor_heating(
    Fluid.of('example:hot_reactor_fuel', 1000),
    Fluid.of('example:reactor_fuel', 1000)
  ).priority(50)
})

AtomicEmbersEvents.materials(event => {
  event.fluidMaterial('example:reactor_fuel', {
    radiationPerBucket: 0.4,
    reactivity: 1.2,
    specificHeatCapacity: 0.8
  })
  event.fluidMaterial('example:hot_reactor_fuel', {
    radiationPerBucket: 1.0
  })
})
```
