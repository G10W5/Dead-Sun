# Zombie Outbreak

**The zombie apocalypse survival mod that turns Minecraft into a relentless outbreak.**

The sun no longer protects you. Zombies roam in broad daylight, torches are your refuge, and every dimension has fallen. Every feature is toggleable and configurable — tune the outbreak as brutal or mild as you want.

---

## The Outbreak

**Zombies own every dimension.** By default, only zombies spawn in the Overworld, the Nether, and the End. Skeletons, creepers, spiders, and pillager patrols are replaced unless you toggle `allowOtherHostileMobs` on.

**Natural pacing & full cave density.** Spawning runs directly through Minecraft's native chunk spawner with balanced Overworld surface/cave cap headroom (`40%` surface cap share, default cap `70`, groups of `2–4`), keeping caves threatening even in broad daylight without artificial spawn bursts.

**Biome-native zombies & safe biomes.** Spawns **Husks** in deserts, **Frostbites** in Ice Caves and icy biomes, **Drowned** in water, and rare curable **Zombie Villagers** (`useBiomeZombieVariants`), while respecting naturally safe biomes like Mushroom Fields and the Deep Dark. Newly generated villages spawn as **Abandoned Zombie Villages** by default (`abandonedVillages`).

**Sunlight is no longer safe.** Zombies (including Frostbites) do not burn in daylight and spawn across open terrain at noon just as readily as at midnight.

**Torches create safety zones.** Torches, soul torches, copper torches, and lanterns block zombie spawns within a configurable radius (default `8` blocks).

---

## Loot Bags

Since non-zombie hostiles are replaced by default, **Loot Bags** drop from zombie kills (`25%` default) to keep progression intact:

- **Overworld Loot Bags:** Gunpowder, Bone, String, Spider Eye, XP Bottles
- **Nether Loot Bags:** Quartz, Bone, Gold Nuggets, Ghast Tear, XP Bottles
- **End Loot Bags:** Ender Pearl, Ender Eye, XP Bottles

Ender pearls also drop directly from zombies (`2%` default chance) so End progression stays smooth.

---

## Smart Zombies

Zombies aren't just mindless — they work together to breach your defenses:

**Coordinated Flanking** — Groups spread out and approach from multiple angles instead of lining up in a single chokepoint.

**Pile-Up Climbing** — Zombies climb on top of each other to scale walls and pillars up to configurable heights.

**Crawling & Swimming** — Zombies squeeze through 1-block gaps and swim smoothly toward targets and up onto dry banks.

**Close-Range Leap** — Zombies lunge at nearby targets unless you're sneaking.

**Sound Tracking & Light Attraction** — Breaking blocks and loud actions draw zombies from afar (sneaking muffles you), and zombies gravitate toward light sources at night.

**Noisy Zombies & Wandering Hordes** — Zombies call out to nearby packs on sight (avoided by sneaking) and periodically converge into wandering hordes.

---

## Zombie Variants

Not all infected are the same:

| Variant | Chance | Behavior |
|---------|--------|----------|
| **Runner** | 4% | 45% faster movement speed |
| **Jumper** | 2.5% | Enhanced leap range with feather boost |
| **Exploder** | 1.5% | Carries TNT, 2.5-second fuse, explodes like a creeper |
| **Brute** | 2.5% | Slower tank armed with Strength I and an iron axe |
| **Alpha** | 1.5% | 60 HP, 1.5x scale, heavy melee damage, guaranteed bonus loot |

Alpha stacks with any variant, while Biome-Native special zombies (Frostbite, Drowned, Zombie Villager) keep their native abilities and gear.

---

## Every Feature is Toggleable

Every mechanic is configurable in `config/zombieoutbreak.json` or through the in-game config screen (optional **Cloth Config** / **Mod Menu**):

- **Spawn Settings & Dimension Caps** — Biome variants, group size (`minGroupSize`/`maxGroupSize`), baby zombies, `allowOtherHostileMobs`, `abandonedVillages`, `maxZombiesOverworld` / `Nether` / `End`
- **Zombie Behavior** — Leap, pile-up climbing, crawling, swimming, coordinated flanking
- **Torch Safety & Block Light** — Torch radius (`8` default) and optional `maxBlockLight`
- **Awareness & Hordes** — Sound tracking, light attraction, noisy zombie calls, wandering hordes
- **Variants, Alphas & Loot** — Per-variant chances, stats, and Loot Bag / Ender Pearl drop rates
- **Days Before Activation** — Optional grace period (`daysBeforeActivation`) before the outbreak begins

---

## Technical Details

- **Platform:** Fabric + NeoForge (single universal JAR)
- **Minecraft Version:** 26.4 (The Deep Freeze)
- **Config:** `config/zombieoutbreak.json` + in-game screen via Cloth Config / Mod Menu
- **Compatibility:** Built for vanilla-native spawning and high modpack compatibility; may overlap with other mods that overhaul zombie AI or hostile spawn pools.

---

## Installation

1. Install **Fabric** or **NeoForge** for Minecraft **26.4**.
2. Drop `ZombieOutbreak-1.6.0-universal.jar` into your `mods` folder.
3. *(Optional)* Install **Cloth Config** (and **Mod Menu** on Fabric) for the in-game config UI.
