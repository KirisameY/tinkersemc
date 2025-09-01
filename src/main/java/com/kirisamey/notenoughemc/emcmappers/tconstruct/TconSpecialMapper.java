package com.kirisamey.notenoughemc.emcmappers.tconstruct;

import com.electronwill.nightconfig.core.file.CommentedFileConfig;
import com.kirisamey.notenoughemc.utils.EMCMapperUtils;
import moze_intel.projecte.api.mapper.EMCMapper;
import moze_intel.projecte.api.mapper.IEMCMapper;
import moze_intel.projecte.api.mapper.collector.IMappingCollector;
import moze_intel.projecte.api.nss.NSSFluid;
import moze_intel.projecte.api.nss.NSSItem;
import moze_intel.projecte.api.nss.NormalizedSimpleStack;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.ReloadableServerResources;
import net.minecraft.server.packs.resources.ResourceManager;

import java.util.HashMap;
import java.util.Map;

@EMCMapper(requiredMods = "tconstruct")
public class TconSpecialMapper implements IEMCMapper<NormalizedSimpleStack, Long> {

    @Override public String getName() {
        return "tinkers' special mapper";
    }

    @Override public String getDescription() {
        return "";
    }

    @Override
    public void addMappings(IMappingCollector<NormalizedSimpleStack, Long> iMappingCollector,
                            CommentedFileConfig commentedFileConfig, ReloadableServerResources reloadableServerResources,
                            RegistryAccess registryAccess, ResourceManager resourceManager) {
        var collector = EMCMapperUtils.getCollector(iMappingCollector);
        if (collector == null) return;

        {
            // gold casts
            Map<NormalizedSimpleStack, Integer> input = new HashMap<>();
            input.put(NSSItem.createItem(ResourceLocation.parse("minecraft:gold_ingot")), 1);
            collector.addConversion(1, NSSItem.createTag(ResourceLocation.parse("tconstruct:casts/gold")), input, EMCMapperUtils.FULL_BIG_FRACTION_ARITHMETIC);
        }

        {
            // cobalt ingot
            Map<NormalizedSimpleStack, Integer> input = new HashMap<>();
            input.put(NSSItem.createTag(ResourceLocation.parse("forge:ingots/netherite_scrap")), 1);
            collector.addConversion(1, NSSItem.createItem(ResourceLocation.parse("tconstruct:cobalt_ingot")), input, EMCMapperUtils.FULL_BIG_FRACTION_ARITHMETIC);
        }

        {
            // slime crystals
            Map<NormalizedSimpleStack, Integer> input = new HashMap<>();
            input.put(NSSItem.createItem(ResourceLocation.parse("minecraft:slime_ball")), 1);
            collector.addConversion(1, NSSItem.createItem(ResourceLocation.parse("tconstruct:earth_slime_crystal")), input, EMCMapperUtils.FULL_BIG_FRACTION_ARITHMETIC);

            input = new HashMap<>();
            input.put(NSSItem.createItem(ResourceLocation.parse("tconstruct:earth_slime_crystal")), 4);
            collector.addConversion(1, NSSItem.createItem(ResourceLocation.parse("tconstruct:sky_slime_crystal")), input, EMCMapperUtils.FULL_BIG_FRACTION_ARITHMETIC);

            input = new HashMap<>();
            input.put(NSSItem.createItem(ResourceLocation.parse("tconstruct:sky_slime_crystal")), 8);
            collector.addConversion(1, NSSItem.createItem(ResourceLocation.parse("tconstruct:ichor_slime_crystal")), input, EMCMapperUtils.FULL_BIG_FRACTION_ARITHMETIC);

            input = new HashMap<>();
            input.put(NSSItem.createItem(ResourceLocation.parse("tconstruct:ichor_slime_crystal")), 8);
            collector.addConversion(1, NSSItem.createItem(ResourceLocation.parse("tconstruct:ender_slime_crystal")), input, EMCMapperUtils.FULL_BIG_FRACTION_ARITHMETIC);
        }

        {
            // slime grass
            Map<NormalizedSimpleStack, Integer> input = new HashMap<>();
            String[] grassTypes = {"earth", "sky", "ichor", "ender", "blood"};

            for (var slimeType : grassTypes) {
                input.put(NSSItem.createItem(ResourceLocation.parse("minecraft:dirt")), 1);
                collector.addConversion(1, NSSItem.createItem(ResourceLocation.parse("tconstruct:" + slimeType + "_vanilla_slime_grass")), input, EMCMapperUtils.FULL_BIG_FRACTION_ARITHMETIC);

                input = new HashMap<>();
                input.put(NSSItem.createItem(ResourceLocation.parse("tconstruct:earth_slime_dirt")), 1);
                collector.addConversion(1, NSSItem.createItem(ResourceLocation.parse("tconstruct:" + slimeType + "_earth_slime_grass")), input, EMCMapperUtils.FULL_BIG_FRACTION_ARITHMETIC);

                input = new HashMap<>();
                input.put(NSSItem.createItem(ResourceLocation.parse("tconstruct:sky_slime_dirt")), 1);
                collector.addConversion(1, NSSItem.createItem(ResourceLocation.parse("tconstruct:" + slimeType + "_sky_slime_grass")), input, EMCMapperUtils.FULL_BIG_FRACTION_ARITHMETIC);

                input = new HashMap<>();
                input.put(NSSItem.createItem(ResourceLocation.parse("tconstruct:ichor_slime_dirt")), 1);
                collector.addConversion(1, NSSItem.createItem(ResourceLocation.parse("tconstruct:" + slimeType + "_ichor_slime_grass")), input, EMCMapperUtils.FULL_BIG_FRACTION_ARITHMETIC);

                input = new HashMap<>();
                input.put(NSSItem.createItem(ResourceLocation.parse("tconstruct:ender_slime_dirt")), 1);
                collector.addConversion(1, NSSItem.createItem(ResourceLocation.parse("tconstruct:" + slimeType + "_ender_slime_grass")), input, EMCMapperUtils.FULL_BIG_FRACTION_ARITHMETIC);
            }
        }

        {
            // fuck the ichor & blaze blood
            Map<NormalizedSimpleStack, Integer> input = new HashMap<>();
            input.put(NSSItem.createItem(ResourceLocation.parse("tconstruct:ichor_slime_crystal")), 1);
            collector.addConversion(250, NSSFluid.createFluid(ResourceLocation.parse("tconstruct:ichor")), input, EMCMapperUtils.FULL_BIG_FRACTION_ARITHMETIC);

            input = new HashMap<>();
            input.put(NSSItem.createItem(ResourceLocation.parse("minecraft:blaze_rod")), 1);
            collector.addConversion(100, NSSFluid.createFluid(ResourceLocation.parse("tconstruct:blazing_blood")), input, EMCMapperUtils.FULL_BIG_FRACTION_ARITHMETIC);
        }
    }
}
