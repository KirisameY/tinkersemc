package com.kirisamey.notenoughemc.utils;

import com.mojang.logging.LogUtils;
import moze_intel.projecte.api.mapper.arithmetic.IValueArithmetic;
import moze_intel.projecte.api.mapper.collector.IExtendedMappingCollector;
import moze_intel.projecte.api.mapper.collector.IMappingCollector;
import moze_intel.projecte.api.nss.NormalizedSimpleStack;
import moze_intel.projecte.emc.arithmetic.FullBigFractionArithmetic;
import moze_intel.projecte.shaded.org.apache.commons.math3.fraction.BigFraction;

import javax.annotation.Nullable;

public class EMCMapperUtils {
    public static final FullBigFractionArithmetic FULL_BIG_FRACTION_ARITHMETIC = new FullBigFractionArithmetic();

    @Nullable
    public static IExtendedMappingCollector<NormalizedSimpleStack, Long, IValueArithmetic<BigFraction>> getCollector(
            IMappingCollector<NormalizedSimpleStack, Long> iMappingCollector
    ) {
        IExtendedMappingCollector<NormalizedSimpleStack, Long, IValueArithmetic<BigFraction>> collector;
        try {
            collector = (IExtendedMappingCollector<NormalizedSimpleStack, Long, IValueArithmetic<BigFraction>>) iMappingCollector;
        } catch (ClassCastException e) {
            LogUtils.getLogger().atError().log("Unexpected situation: MappingCollector is not IExtendedMappingCollector!");
            return null;
        }
        return collector;
    }
}
