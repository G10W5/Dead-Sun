<p align="center"><img src="docs/banners/hero.png" alt="Zombie Outbreak" width="100%" /></p>

# Zombie Outbreak

Hardcore zombie apocalypse survival mod for **Minecraft 26.4 / 26.4.1** (Fabric & NeoForge universal JAR). Zombies don't burn in daylight, spawn across all dimensions, and actively hunt you down.

| | |
|---|---|
| <img src="docs/screenshots/daylight_horde.png" alt="Daylight Hordes & Abandoned Villages" width="100%" /><br/><sub><strong>Daylight Hordes & Abandoned Villages</strong></sub> | <img src="docs/screenshots/frostbite_caves.png" alt="Frostbites in Ice Caves" width="100%" /><br/><sub><strong>Frostbites in Ice Caves</strong></sub> |
| <img src="docs/screenshots/zombie_pileup.png" alt="Zombie Pile-Up Climbing" width="100%" /><br/><sub><strong>Zombie Pile-Up Climbing</strong></sub> | <img src="docs/screenshots/variants_alpha.png" alt="Nether Alphas & Variants" width="100%" /><br/><sub><strong>Nether Alphas & Variants</strong></sub> |

<p align="center">
  <img src="docs/screenshots/nether_and_end.png" alt="Nether and End Spawning" width="100%" /><br/>
  <sub><strong>Nether & End Spawning</strong>: Full zombie takeover across the Nether and the End with per-dimension spawn caps.</sub>
</p>

## Features

- **Natural Daylight Spawning**: Runs through Minecraft's native chunk spawner with balanced Overworld surface/cave cap headroom (`40%` surface cap share so caves stay populated), biome-native zombies (Frostbites in Ice Caves & icy biomes, Husks in deserts, Drowned in water, curable Zombie Villagers), respects naturally safe biomes (Mushroom Fields, Deep Dark), and replaces other hostiles & pillager patrols by default (`allowOtherHostileMobs` to keep them).
- **Nether & End Spawning**: Zombies spawn naturally across both the Nether and open End islands with dedicated per-dimension mob caps (`maxZombiesNether`, `maxZombiesEnd`) and dimension-specific Loot Bags.
- **Abandoned Villages**: All newly generated villages spawn as abandoned zombie villages by default (`abandonedVillages`).
- **Torch Safe Zones**: Torches, soul torches, copper torches, and lanterns block zombie spawns within a configurable radius (default `8` blocks).
- **Smart Movement**: Zombies climb on each other to scale walls, crawl through 1-block gaps, swim toward targets, leap at close range, and flank in groups.
- **Awareness & Hordes**: Zombies investigate player sounds, move toward light at night, call nearby zombies on sight, and roam in wandering hordes. Sneaking reduces noise and avoids leaps/calls.
- **Variants & Alphas**: Rare **Alpha** zombies (higher HP, damage, scale, guaranteed loot) plus **Runner**, **Jumper**, **Exploder**, and **Brute** variants.
- **Loot Bags**: Zombies drop dimension-specific Loot Bags (default `25%`) and rare Ender Pearls (`2%`) so progression stays intact without other mobs.
- **Grace Period**: Optional `daysBeforeActivation` delay before apocalypse mechanics kick in.

## Loot Bags

| Overworld | Nether | End |
|---|---|---|
| Gunpowder (1–3) | Quartz (6–13) | Ender Pearl (1–3) |
| Bone (1–3) | Bone (3–5) | Ender Eye (1) |
| String (2–4) | Gold Nuggets (5–13) | XP Bottle (5–12) |
| Spider Eye (1–2) | Ghast Tear (1–2) | |
| XP Bottle (3–7) | XP Bottle (3–7) | |

## Installation

1. Install **Fabric** or **NeoForge** for Minecraft `26.4` / `26.4.1`.
2. Drop `ZombieOutbreak-1.6.1-universal.jar` into your `mods` folder.
3. *(Optional)* Install **Cloth Config** (and **Mod Menu** on Fabric) for the in-game settings screen.

## Configuration

Every feature is toggleable in `config/zombieoutbreak.json` or via the in-game Cloth Config screen:

- **Spawning & Caps**: `useBiomeZombieVariants`, `groupSpawning`, `minGroupSize`/`maxGroupSize`, `allowBabyZombies`, `allowOtherHostileMobs`, `abandonedVillages`, per-dimension caps (`maxZombiesOverworld` / `Nether` / `End`)
- **Safety & Activation**: `torchRadius`, `maxBlockLight`, `daysBeforeActivation`
- **Behavior & AI**: `zombieLeap`, `zombiePileUp`, `zombieCrawling`, `zombieSwimming`, `coordinatedFlanking`, `soundTracking`, `lightTracking`, `wanderingHordes`, `noisyZombies`
- **Variants, Alphas & Loot**: individual chances/stats for Alphas, Runners, Jumpers, Exploders, Brutes, and drop rates (`lootBagDropChance`, `enderPearlDropChance`, `enderPearlChance`)

## Building from Source

Requires **JDK 25**:

```bash
./gradlew clean build
```

Universal JAR output: `build/universal/`.
