package net.lcc.sollib;

import net.lcc.sollib.api.common.SolRegistries;
import net.lcc.sollib.api.common.config.SolConfig;
import net.lcc.sollib.api.common.registry.SolModContainer;
import net.lcc.sollib.api.common.registry.holder.DensityFunctionHolder;
import net.lcc.sollib.api.common.registry.holder.WoodSetHolder;
import net.lcc.sollib.api.common.worldgen.density.ProgressionDensityFunction;
import net.lcc.sollib.api.event.SEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.material.PushReaction;

public class SolLib {
    public static final String MOD_ID = "sollib";
    public static final SolModContainer MOD = new SolModContainer("SolLib", MOD_ID) {
        @Override
        public Iterable<SolConfig> getConfigs() {
            return SolRegistries.CONFIG.getAll();
        }
    };

    public static void init() {
        SEvents.load();
        MOD.createConfig(MOD_ID, 1.0, builder -> {});

        MOD.register(DensityFunctionHolder.class, "progression", () -> ProgressionDensityFunction.CODEC);
/*
        MOD.register(WoodSetHolder.class, "eden", WoodSetHolder.of(BlockSetType.CHERRY, WoodType.CHERRY,
                BlockBehaviour.Properties.copy(Blocks.OAK_LOG), BlockBehaviour.Properties.copy(Blocks.OAK_PLANKS),
                BlockBehaviour.Properties.copy(Blocks.OAK_PLANKS).noCollission().strength(0.5F).pushReaction(PushReaction.DESTROY),
                ItemTags.ACACIA_LOGS));*/
    }
}