package com.kirisamey.notenoughemc.emcmappers.tconstruct;

import com.electronwill.nightconfig.core.file.CommentedFileConfig;
import com.kirisamey.notenoughemc.utils.EMCMapperUtils;
import com.mojang.logging.LogUtils;
import moze_intel.projecte.api.mapper.EMCMapper;
import moze_intel.projecte.api.mapper.IEMCMapper;
import moze_intel.projecte.api.mapper.arithmetic.IValueArithmetic;
import moze_intel.projecte.api.mapper.collector.IExtendedMappingCollector;
import moze_intel.projecte.api.mapper.collector.IMappingCollector;
import moze_intel.projecte.api.nss.NSSItem;
import moze_intel.projecte.api.nss.NSSTag;
import moze_intel.projecte.api.nss.NormalizedSimpleStack;
import moze_intel.projecte.shaded.org.apache.commons.math3.fraction.BigFraction;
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
    }
}
