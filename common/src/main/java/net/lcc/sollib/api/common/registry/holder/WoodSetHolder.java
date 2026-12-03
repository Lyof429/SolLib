package net.lcc.sollib.api.common.registry.holder;

import net.lcc.sollib.api.common.registry.Holder;
import net.lcc.sollib.api.common.registry.SolModContainer;
import net.lcc.sollib.api.common.registry.data.block.BlockModel;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;

import java.util.function.Supplier;

public class WoodSetHolder extends Holder<WoodSetHolder.WoodSet> {
    protected record WoodSet(BlockSetType blockSetType, WoodType woodType, BlockBehaviour.Properties properties,
                          BlockBehaviour.Properties passableProperties, TagKey<Block> logTag) {}

    public static Supplier<WoodSet> of(BlockSetType blockSetType, WoodType woodType, BlockBehaviour.Properties properties,
                                       BlockBehaviour.Properties passableProperties, TagKey<Block> logTag) {
        return () -> new WoodSet(blockSetType, woodType, properties, passableProperties, logTag);
    }

    protected BlockHolder log;
    protected BlockHolder strippedLog;
    protected BlockHolder wood;
    protected BlockHolder strippedWood;
    protected BlockHolder planks;
    protected BlockHolder stairs;
    protected BlockHolder slab;
    protected BlockHolder fence;
    protected BlockHolder fenceGate;
    protected BlockHolder door;
    protected BlockHolder trapDoor;
    protected BlockHolder pressurePlate;
    protected BlockHolder button;
    protected BlockHolder sign;
    protected BlockHolder hangingSign;

    public WoodSetHolder(SolModContainer mod, String name, Supplier<WoodSet> entrySupplier) {
        super(mod, name, entrySupplier);

        log = mod.register(BlockHolder.class, name + "_log", () -> new RotatedPillarBlock(get().properties))
                .dropsSelf().withFlammability(5, 5).withModel(BlockModel.PILLAR)
                .withItem(it -> it.withTags(ItemTags.LOGS_THAT_BURN))
                .withTags(get().logTag);
    }
}
