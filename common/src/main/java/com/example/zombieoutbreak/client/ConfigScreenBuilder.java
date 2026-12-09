package com.example.zombieoutbreak.client;

import com.example.zombieoutbreak.config.ModConfig;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import me.shedaniel.clothconfig2.impl.builders.SubCategoryBuilder;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class ConfigScreenBuilder {

    public static Screen buildScreen(Screen parent) {
        ModConfig config = ModConfig.getInstance();

        ConfigBuilder builder = ConfigBuilder.create()
                .setParentScreen(parent)
                .setTitle(Component.translatable("config.zombieoutbreak.title"))
                .setSavingRunnable(ModConfig::save);

        ConfigEntryBuilder entry = builder.entryBuilder();
        ConfigCategory general = builder.getOrCreateCategory(Component.translatable("config.zombieoutbreak.general"));

        // Spawn Settings
        SubCategoryBuilder spawnSub = entry.startSubCategory(Component.translatable("config.zombieoutbreak.subcat.spawn"));
        spawnSub.add(entry.startBooleanToggle(Component.translatable("config.zombieoutbreak.useBiomeZombieVariants"), config.isUseBiomeZombieVariants())
                .setDefaultValue(true).setSaveConsumer(config::setUseBiomeZombieVariants)
                .setTooltip(Component.translatable("config.zombieoutbreak.useBiomeZombieVariants.tooltip")).build());
        spawnSub.add(entry.startIntSlider(Component.translatable("config.zombieoutbreak.maxBlockLight"), config.getMaxBlockLight(), -1, 15)
                .setDefaultValue(-1).setSaveConsumer(config::setMaxBlockLight)
                .setTooltip(Component.translatable("config.zombieoutbreak.maxBlockLight.tooltip")).build());
        spawnSub.add(entry.startBooleanToggle(Component.translatable("config.zombieoutbreak.groupSpawning"), config.isGroupSpawning())
                .setDefaultValue(true).setSaveConsumer(config::setGroupSpawning)
                .setTooltip(Component.translatable("config.zombieoutbreak.groupSpawning.tooltip")).build());
        spawnSub.add(entry.startIntSlider(Component.translatable("config.zombieoutbreak.minGroupSize"), config.getMinGroupSize(), 1, 6)
                .setDefaultValue(2).setSaveConsumer(config::setMinGroupSize)
                .setTooltip(Component.translatable("config.zombieoutbreak.minGroupSize.tooltip")).build());
        spawnSub.add(entry.startIntSlider(Component.translatable("config.zombieoutbreak.maxGroupSize"), config.getMaxGroupSize(), 2, 8)
                .setDefaultValue(4).setSaveConsumer(config::setMaxGroupSize)
                .setTooltip(Component.translatable("config.zombieoutbreak.maxGroupSize.tooltip")).build());
        spawnSub.add(entry.startBooleanToggle(Component.translatable("config.zombieoutbreak.allowBabyZombies"), config.isAllowBabyZombies())
                .setDefaultValue(true).setSaveConsumer(config::setAllowBabyZombies)
                .setTooltip(Component.translatable("config.zombieoutbreak.allowBabyZombies.tooltip")).build());
        spawnSub.add(entry.startBooleanToggle(Component.translatable("config.zombieoutbreak.allowOtherHostileMobs"), config.isAllowOtherHostileMobs())
                .setDefaultValue(false).setSaveConsumer(config::setAllowOtherHostileMobs)
                .setTooltip(Component.translatable("config.zombieoutbreak.allowOtherHostileMobs.tooltip")).build());
        spawnSub.add(entry.startBooleanToggle(Component.translatable("config.zombieoutbreak.abandonedVillages"), config.isAbandonedVillages())
                .setDefaultValue(true).setSaveConsumer(config::setAbandonedVillages)
                .setTooltip(Component.translatable("config.zombieoutbreak.abandonedVillages.tooltip")).build());
        general.addEntry(spawnSub.build());

        // Dimension Caps
        SubCategoryBuilder dimSub = entry.startSubCategory(Component.translatable("config.zombieoutbreak.subcat.dimensions"));
        dimSub.add(entry.startIntSlider(Component.translatable("config.zombieoutbreak.maxZombiesOverworld"), config.getMaxZombiesOverworld(), 10, 200)
                .setDefaultValue(70).setSaveConsumer(config::setMaxZombiesOverworld)
                .setTooltip(Component.translatable("config.zombieoutbreak.maxZombiesOverworld.tooltip")).build());
        dimSub.add(entry.startIntSlider(Component.translatable("config.zombieoutbreak.maxZombiesEnd"), config.getMaxZombiesEnd(), 10, 300)
                .setDefaultValue(50).setSaveConsumer(config::setMaxZombiesEnd)
                .setTooltip(Component.translatable("config.zombieoutbreak.maxZombiesEnd.tooltip")).build());
        dimSub.add(entry.startIntSlider(Component.translatable("config.zombieoutbreak.maxZombiesNether"), config.getMaxZombiesNether(), 10, 200)
                .setDefaultValue(45).setSaveConsumer(config::setMaxZombiesNether)
                .setTooltip(Component.translatable("config.zombieoutbreak.maxZombiesNether.tooltip")).build());
        general.addEntry(dimSub.build());

        // Loot
        SubCategoryBuilder lootSub = entry.startSubCategory(Component.translatable("config.zombieoutbreak.subcat.loot"));
        lootSub.add(entry.startFloatField(Component.translatable("config.zombieoutbreak.lootBagDropChance"), config.getLootBagDropChance())
                .setDefaultValue(0.25f).setMin(0.0f).setMax(1.0f).setSaveConsumer(config::setLootBagDropChance)
                .setTooltip(Component.translatable("config.zombieoutbreak.lootBagDropChance.tooltip")).build());
        lootSub.add(entry.startFloatField(Component.translatable("config.zombieoutbreak.enderPearlDropChance"), config.getEnderPearlDropChance())
                .setDefaultValue(0.02f).setMin(0.0f).setMax(1.0f).setSaveConsumer(config::setEnderPearlDropChance)
                .setTooltip(Component.translatable("config.zombieoutbreak.enderPearlDropChance.tooltip")).build());
        lootSub.add(entry.startFloatField(Component.translatable("config.zombieoutbreak.enderPearlChance"), config.getEnderPearlChance())
                .setDefaultValue(0.30f).setMin(0.0f).setMax(1.0f).setSaveConsumer(config::setEnderPearlChance)
                .setTooltip(Component.translatable("config.zombieoutbreak.enderPearlChance.tooltip")).build());
        general.addEntry(lootSub.build());

        // Zombie Behavior
        SubCategoryBuilder behavSub = entry.startSubCategory(Component.translatable("config.zombieoutbreak.subcat.behavior"));
        behavSub.add(entry.startBooleanToggle(Component.translatable("config.zombieoutbreak.zombieLeap"), config.isZombieLeap())
                .setDefaultValue(true).setSaveConsumer(config::setZombieLeap)
                .setTooltip(Component.translatable("config.zombieoutbreak.zombieLeap.tooltip")).build());
        behavSub.add(entry.startBooleanToggle(Component.translatable("config.zombieoutbreak.zombiePileUp"), config.isZombiePileUp())
                .setDefaultValue(true).setSaveConsumer(config::setZombiePileUp)
                .setTooltip(Component.translatable("config.zombieoutbreak.zombiePileUp.tooltip")).build());
        behavSub.add(entry.startBooleanToggle(Component.translatable("config.zombieoutbreak.zombieCrawling"), config.isZombieCrawling())
                .setDefaultValue(true).setSaveConsumer(config::setZombieCrawling)
                .setTooltip(Component.translatable("config.zombieoutbreak.zombieCrawling.tooltip")).build());
        behavSub.add(entry.startBooleanToggle(Component.translatable("config.zombieoutbreak.zombieSwimming"), config.isZombieSwimming())
                .setDefaultValue(true).setSaveConsumer(config::setZombieSwimming)
                .setTooltip(Component.translatable("config.zombieoutbreak.zombieSwimming.tooltip")).build());
        behavSub.add(entry.startFloatField(Component.translatable("config.zombieoutbreak.leapStrength"), config.getLeapStrength())
                .setDefaultValue(0.6f).setMin(0.1f).setMax(2.0f).setSaveConsumer(config::setLeapStrength)
                .setTooltip(Component.translatable("config.zombieoutbreak.leapStrength.tooltip")).build());
        behavSub.add(entry.startFloatField(Component.translatable("config.zombieoutbreak.leapHeight"), config.getLeapHeight())
                .setDefaultValue(0.4f).setMin(0.1f).setMax(2.0f).setSaveConsumer(config::setLeapHeight)
                .setTooltip(Component.translatable("config.zombieoutbreak.leapHeight.tooltip")).build());
        behavSub.add(entry.startIntSlider(Component.translatable("config.zombieoutbreak.leapCooldown"), config.getLeapCooldown(), 20, 400)
                .setDefaultValue(140).setSaveConsumer(config::setLeapCooldown)
                .setTooltip(Component.translatable("config.zombieoutbreak.leapCooldown.tooltip")).build());
        behavSub.add(entry.startIntSlider(Component.translatable("config.zombieoutbreak.pileUpMinGroupSize"), config.getPileUpMinGroupSize(), 2, 8)
                .setDefaultValue(3).setSaveConsumer(config::setPileUpMinGroupSize)
                .setTooltip(Component.translatable("config.zombieoutbreak.pileUpMinGroupSize.tooltip")).build());
        behavSub.add(entry.startFloatField(Component.translatable("config.zombieoutbreak.climbSpeedMin"), config.getClimbSpeedMin())
                .setDefaultValue(0.12f).setMin(0.05f).setMax(0.3f).setSaveConsumer(config::setClimbSpeedMin)
                .setTooltip(Component.translatable("config.zombieoutbreak.climbSpeedMin.tooltip")).build());
        behavSub.add(entry.startFloatField(Component.translatable("config.zombieoutbreak.climbSpeedMax"), config.getClimbSpeedMax())
                .setDefaultValue(0.22f).setMin(0.1f).setMax(0.5f).setSaveConsumer(config::setClimbSpeedMax)
                .setTooltip(Component.translatable("config.zombieoutbreak.climbSpeedMax.tooltip")).build());
        behavSub.add(entry.startFloatField(Component.translatable("config.zombieoutbreak.climbStepMin"), config.getClimbStepMin())
                .setDefaultValue(1.6f).setMin(0.5f).setMax(3.0f).setSaveConsumer(config::setClimbStepMin)
                .setTooltip(Component.translatable("config.zombieoutbreak.climbStepMin.tooltip")).build());
        behavSub.add(entry.startFloatField(Component.translatable("config.zombieoutbreak.climbStepMax"), config.getClimbStepMax())
                .setDefaultValue(2.1f).setMin(1.0f).setMax(4.0f).setSaveConsumer(config::setClimbStepMax)
                .setTooltip(Component.translatable("config.zombieoutbreak.climbStepMax.tooltip")).build());
        behavSub.add(entry.startIntSlider(Component.translatable("config.zombieoutbreak.maxWallScan"), config.getMaxWallScan(), 2, 16)
                .setDefaultValue(8).setSaveConsumer(config::setMaxWallScan)
                .setTooltip(Component.translatable("config.zombieoutbreak.maxWallScan.tooltip")).build());
        general.addEntry(behavSub.build());

        // Torch Safety
        SubCategoryBuilder torchSub = entry.startSubCategory(Component.translatable("config.zombieoutbreak.subcat.torch"));
        torchSub.add(entry.startIntSlider(Component.translatable("config.zombieoutbreak.torchRadius"), config.getTorchRadius(), 0, 32)
                .setDefaultValue(8).setSaveConsumer(config::setTorchRadius)
                .setTooltip(Component.translatable("config.zombieoutbreak.torchRadius.tooltip")).build());
        general.addEntry(torchSub.build());

        // Days Before Activation
        SubCategoryBuilder activationSub = entry.startSubCategory(Component.translatable("config.zombieoutbreak.subcat.activation"));
        activationSub.add(entry.startIntSlider(Component.translatable("config.zombieoutbreak.daysBeforeActivation"), config.getDaysBeforeActivation(), 0, 100)
                .setDefaultValue(0).setSaveConsumer(config::setDaysBeforeActivation)
                .setTooltip(Component.translatable("config.zombieoutbreak.daysBeforeActivation.tooltip")).build());
        general.addEntry(activationSub.build());

        // Sound Tracking
        SubCategoryBuilder soundSub = entry.startSubCategory(Component.translatable("config.zombieoutbreak.subcat.soundTracking"));
        soundSub.add(entry.startBooleanToggle(Component.translatable("config.zombieoutbreak.soundTracking"), config.isSoundTracking())
                .setDefaultValue(true).setSaveConsumer(config::setSoundTracking)
                .setTooltip(Component.translatable("config.zombieoutbreak.soundTracking.tooltip")).build());
        soundSub.add(entry.startIntSlider(Component.translatable("config.zombieoutbreak.soundHearRange"), config.getSoundHearRange(), 8, 128)
                .setDefaultValue(12).setSaveConsumer(config::setSoundHearRange)
                .setTooltip(Component.translatable("config.zombieoutbreak.soundHearRange.tooltip")).build());
        soundSub.add(entry.startIntSlider(Component.translatable("config.zombieoutbreak.soundDecayTime"), config.getSoundDecayTime(), 60, 600)
                .setDefaultValue(200).setSaveConsumer(config::setSoundDecayTime)
                .setTooltip(Component.translatable("config.zombieoutbreak.soundDecayTime.tooltip")).build());
        general.addEntry(soundSub.build());

        // Light Tracking
        SubCategoryBuilder lightSub = entry.startSubCategory(Component.translatable("config.zombieoutbreak.subcat.lightTracking"));
        lightSub.add(entry.startBooleanToggle(Component.translatable("config.zombieoutbreak.lightTracking"), config.isLightTracking())
                .setDefaultValue(true).setSaveConsumer(config::setLightTracking)
                .setTooltip(Component.translatable("config.zombieoutbreak.lightTracking.tooltip")).build());
        lightSub.add(entry.startIntSlider(Component.translatable("config.zombieoutbreak.lightSearchRange"), config.getLightSearchRange(), 16, 128)
                .setDefaultValue(32).setSaveConsumer(config::setLightSearchRange)
                .setTooltip(Component.translatable("config.zombieoutbreak.lightSearchRange.tooltip")).build());
        lightSub.add(entry.startFloatField(Component.translatable("config.zombieoutbreak.lightMinBrightness"), config.getLightMinBrightness())
                .setDefaultValue(0.2f).setMin(0.1f).setMax(1.0f).setSaveConsumer(config::setLightMinBrightness)
                .setTooltip(Component.translatable("config.zombieoutbreak.lightMinBrightness.tooltip")).build());
        general.addEntry(lightSub.build());

        // Wandering Hordes
        SubCategoryBuilder hordeSub = entry.startSubCategory(Component.translatable("config.zombieoutbreak.subcat.hordes"));
        hordeSub.add(entry.startBooleanToggle(Component.translatable("config.zombieoutbreak.wanderingHordes"), config.isWanderingHordes())
                .setDefaultValue(true).setSaveConsumer(config::setWanderingHordes)
                .setTooltip(Component.translatable("config.zombieoutbreak.wanderingHordes.tooltip")).build());
        hordeSub.add(entry.startIntSlider(Component.translatable("config.zombieoutbreak.hordeFrequency"), config.getHordeFrequency(), 10, 120)
                .setDefaultValue(30).setSaveConsumer(config::setHordeFrequency)
                .setTooltip(Component.translatable("config.zombieoutbreak.hordeFrequency.tooltip")).build());
        hordeSub.add(entry.startIntSlider(Component.translatable("config.zombieoutbreak.hordeRange"), config.getHordeRange(), 32, 256)
                .setDefaultValue(128).setSaveConsumer(config::setHordeRange)
                .setTooltip(Component.translatable("config.zombieoutbreak.hordeRange.tooltip")).build());
        general.addEntry(hordeSub.build());

        // Noisy Zombies
        SubCategoryBuilder noisySub = entry.startSubCategory(Component.translatable("config.zombieoutbreak.subcat.noisy"));
        noisySub.add(entry.startBooleanToggle(Component.translatable("config.zombieoutbreak.noisyZombies"), config.isNoisyZombies())
                .setDefaultValue(true).setSaveConsumer(config::setNoisyZombies)
                .setTooltip(Component.translatable("config.zombieoutbreak.noisyZombies.tooltip")).build());
        noisySub.add(entry.startIntSlider(Component.translatable("config.zombieoutbreak.noisyZombieRange"), config.getNoisyZombieRange(), 8, 64)
                .setDefaultValue(24).setSaveConsumer(config::setNoisyZombieRange)
                .setTooltip(Component.translatable("config.zombieoutbreak.noisyZombieRange.tooltip")).build());
        noisySub.add(entry.startIntSlider(Component.translatable("config.zombieoutbreak.noisyZombieCooldown"), config.getNoisyZombieCooldown(), 40, 600)
                .setDefaultValue(300).setSaveConsumer(config::setNoisyZombieCooldown)
                .setTooltip(Component.translatable("config.zombieoutbreak.noisyZombieCooldown.tooltip")).build());
        general.addEntry(noisySub.build());

        // Alpha Zombies
        SubCategoryBuilder alphaSub = entry.startSubCategory(Component.translatable("config.zombieoutbreak.subcat.alpha"));
        alphaSub.add(entry.startBooleanToggle(Component.translatable("config.zombieoutbreak.alphaZombies"), config.isAlphaZombies())
                .setDefaultValue(true).setSaveConsumer(config::setAlphaZombies)
                .setTooltip(Component.translatable("config.zombieoutbreak.alphaZombies.tooltip")).build());
        alphaSub.add(entry.startFloatField(Component.translatable("config.zombieoutbreak.alphaSpawnChance"), config.getAlphaSpawnChance())
                .setDefaultValue(0.015f).setMin(0.0f).setMax(0.1f).setSaveConsumer(config::setAlphaSpawnChance)
                .setTooltip(Component.translatable("config.zombieoutbreak.alphaSpawnChance.tooltip")).build());
        alphaSub.add(entry.startIntSlider(Component.translatable("config.zombieoutbreak.alphaHealth"), config.getAlphaHealth(), 20, 200)
                .setDefaultValue(60).setSaveConsumer(config::setAlphaHealth)
                .setTooltip(Component.translatable("config.zombieoutbreak.alphaHealth.tooltip")).build());
        alphaSub.add(entry.startFloatField(Component.translatable("config.zombieoutbreak.alphaScale"), config.getAlphaScale())
                .setDefaultValue(1.5f).setMin(1.0f).setMax(3.0f).setSaveConsumer(config::setAlphaScale)
                .setTooltip(Component.translatable("config.zombieoutbreak.alphaScale.tooltip")).build());
        alphaSub.add(entry.startFloatField(Component.translatable("config.zombieoutbreak.alphaAttackDamage"), config.getAlphaAttackDamage())
                .setDefaultValue(5.0f).setMin(3.0f).setMax(20.0f).setSaveConsumer(config::setAlphaAttackDamage)
                .setTooltip(Component.translatable("config.zombieoutbreak.alphaAttackDamage.tooltip")).build());
        general.addEntry(alphaSub.build());

        // Zombie Variants
        SubCategoryBuilder variantSub = entry.startSubCategory(Component.translatable("config.zombieoutbreak.subcat.variants"));
        variantSub.add(entry.startBooleanToggle(Component.translatable("config.zombieoutbreak.zombieVariants"), config.isZombieVariants())
                .setDefaultValue(true).setSaveConsumer(config::setZombieVariants)
                .setTooltip(Component.translatable("config.zombieoutbreak.zombieVariants.tooltip")).build());
        variantSub.add(entry.startFloatField(Component.translatable("config.zombieoutbreak.runnerChance"), config.getRunnerChance())
                .setDefaultValue(0.04f).setMin(0.0f).setMax(0.5f).setSaveConsumer(config::setRunnerChance)
                .setTooltip(Component.translatable("config.zombieoutbreak.runnerChance.tooltip")).build());
        variantSub.add(entry.startFloatField(Component.translatable("config.zombieoutbreak.runnerSpeedBoost"), config.getRunnerSpeedBoost())
                .setDefaultValue(0.45f).setMin(0.1f).setMax(3.0f).setSaveConsumer(config::setRunnerSpeedBoost)
                .setTooltip(Component.translatable("config.zombieoutbreak.runnerSpeedBoost.tooltip")).build());
        variantSub.add(entry.startFloatField(Component.translatable("config.zombieoutbreak.jumperChance"), config.getJumperChance())
                .setDefaultValue(0.025f).setMin(0.0f).setMax(0.5f).setSaveConsumer(config::setJumperChance)
                .setTooltip(Component.translatable("config.zombieoutbreak.jumperChance.tooltip")).build());
        variantSub.add(entry.startFloatField(Component.translatable("config.zombieoutbreak.jumperLeapBoost"), config.getJumperLeapBoost())
                .setDefaultValue(0.5f).setMin(0.1f).setMax(2.0f).setSaveConsumer(config::setJumperLeapBoost)
                .setTooltip(Component.translatable("config.zombieoutbreak.jumperLeapBoost.tooltip")).build());
        variantSub.add(entry.startFloatField(Component.translatable("config.zombieoutbreak.exploderChance"), config.getExploderChance())
                .setDefaultValue(0.015f).setMin(0.0f).setMax(0.5f).setSaveConsumer(config::setExploderChance)
                .setTooltip(Component.translatable("config.zombieoutbreak.exploderChance.tooltip")).build());
        variantSub.add(entry.startIntSlider(Component.translatable("config.zombieoutbreak.exploderFuseTime"), config.getExploderFuseTime(), 20, 100)
                .setDefaultValue(50).setSaveConsumer(config::setExploderFuseTime)
                .setTooltip(Component.translatable("config.zombieoutbreak.exploderFuseTime.tooltip")).build());
        variantSub.add(entry.startFloatField(Component.translatable("config.zombieoutbreak.exploderExplosionRadius"), config.getExploderExplosionRadius())
                .setDefaultValue(3.0f).setMin(1.0f).setMax(8.0f).setSaveConsumer(config::setExploderExplosionRadius)
                .setTooltip(Component.translatable("config.zombieoutbreak.exploderExplosionRadius.tooltip")).build());
        variantSub.add(entry.startBooleanToggle(Component.translatable("config.zombieoutbreak.exploderDestroysBlocks"), config.isExploderDestroysBlocks())
                .setDefaultValue(false).setSaveConsumer(config::setExploderDestroysBlocks)
                .setTooltip(Component.translatable("config.zombieoutbreak.exploderDestroysBlocks.tooltip")).build());
        variantSub.add(entry.startFloatField(Component.translatable("config.zombieoutbreak.bruteChance"), config.getBruteChance())
                .setDefaultValue(0.025f).setMin(0.0f).setMax(0.5f).setSaveConsumer(config::setBruteChance)
                .setTooltip(Component.translatable("config.zombieoutbreak.bruteChance.tooltip")).build());
        variantSub.add(entry.startFloatField(Component.translatable("config.zombieoutbreak.bruteSpeedMultiplier"), config.getBruteSpeedMultiplier())
                .setDefaultValue(0.6f).setMin(0.1f).setMax(1.0f).setSaveConsumer(config::setBruteSpeedMultiplier)
                .setTooltip(Component.translatable("config.zombieoutbreak.bruteSpeedMultiplier.tooltip")).build());
        variantSub.add(entry.startIntSlider(Component.translatable("config.zombieoutbreak.bruteStrengthLevel"), config.getBruteStrengthLevel(), 1, 5)
                .setDefaultValue(1).setSaveConsumer(config::setBruteStrengthLevel)
                .setTooltip(Component.translatable("config.zombieoutbreak.bruteStrengthLevel.tooltip")).build());
        general.addEntry(variantSub.build());

        // Coordinated Flanking
        SubCategoryBuilder flankSub = entry.startSubCategory(Component.translatable("config.zombieoutbreak.subcat.flanking"));
        flankSub.add(entry.startBooleanToggle(Component.translatable("config.zombieoutbreak.coordinatedFlanking"), config.isCoordinatedFlanking())
                .setDefaultValue(true).setSaveConsumer(config::setCoordinatedFlanking)
                .setTooltip(Component.translatable("config.zombieoutbreak.coordinatedFlanking.tooltip")).build());
        flankSub.add(entry.startIntSlider(Component.translatable("config.zombieoutbreak.flankingUpdateInterval"), config.getFlankingUpdateInterval(), 5, 40)
                .setDefaultValue(10).setSaveConsumer(config::setFlankingUpdateInterval)
                .setTooltip(Component.translatable("config.zombieoutbreak.flankingUpdateInterval.tooltip")).build());
        flankSub.add(entry.startIntSlider(Component.translatable("config.zombieoutbreak.flankingRange"), config.getFlankingRange(), 16, 64)
                .setDefaultValue(32).setSaveConsumer(config::setFlankingRange)
                .setTooltip(Component.translatable("config.zombieoutbreak.flankingRange.tooltip")).build());
        flankSub.add(entry.startIntSlider(Component.translatable("config.zombieoutbreak.flankingMinGroupSize"), config.getFlankingMinGroupSize(), 2, 8)
                .setDefaultValue(3).setSaveConsumer(config::setFlankingMinGroupSize)
                .setTooltip(Component.translatable("config.zombieoutbreak.flankingMinGroupSize.tooltip")).build());
        flankSub.add(entry.startFloatField(Component.translatable("config.zombieoutbreak.flankingRadius"), (float) config.getFlankingRadius())
                .setDefaultValue(6.0f).setMin(2.0f).setMax(16.0f).setSaveConsumer(v -> config.setFlankingRadius(v))
                .setTooltip(Component.translatable("config.zombieoutbreak.flankingRadius.tooltip")).build());
        flankSub.add(entry.startFloatField(Component.translatable("config.zombieoutbreak.flankingEngageDistance"), (float) config.getFlankingEngageDistance())
                .setDefaultValue(4.0f).setMin(1.0f).setMax(8.0f).setSaveConsumer(v -> config.setFlankingEngageDistance(v))
                .setTooltip(Component.translatable("config.zombieoutbreak.flankingEngageDistance.tooltip")).build());
        flankSub.add(entry.startFloatField(Component.translatable("config.zombieoutbreak.flankingNavSpeed"), (float) config.getFlankingNavSpeed())
                .setDefaultValue(1.0f).setMin(0.5f).setMax(2.0f).setSaveConsumer(v -> config.setFlankingNavSpeed(v))
                .setTooltip(Component.translatable("config.zombieoutbreak.flankingNavSpeed.tooltip")).build());
        general.addEntry(flankSub.build());

        return builder.build();
    }
}
