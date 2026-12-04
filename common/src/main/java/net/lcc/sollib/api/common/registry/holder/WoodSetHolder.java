package net.lcc.sollib.api.common.registry.holder;

import net.lcc.sollib.api.common.registry.Holder;
import net.lcc.sollib.api.common.registry.SolModContainer;
import net.lcc.sollib.api.common.registry.data.block.BlockModel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.HangingSignItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SignItem;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;

import java.util.function.Supplier;

public class WoodSetHolder extends Holder<WoodSetHolder.WoodSet> {
    protected record WoodSet(BlockSetType setType, WoodType woodType, BlockBehaviour.Properties logProperties,
                             BlockBehaviour.Properties planksProperties, BlockBehaviour.Properties passableProperties, TagKey<Item> logTag) {}

    public static Supplier<WoodSet> of(BlockSetType blockSetType, WoodType woodType, BlockBehaviour.Properties logProperties,
                                       BlockBehaviour.Properties planksProperties, BlockBehaviour.Properties passableProperties,
                                       TagKey<Item> logTag) {
        return () -> new WoodSet(blockSetType, woodType, logProperties, planksProperties, passableProperties, logTag);
    }

    protected BlockHolder log;
    protected BlockHolder strippedLog;
    protected BlockHolder wood;
    protected BlockHolder strippedWood;
    protected BlockHolder planks;
    protected BlockHolder sign;
    protected BlockHolder wallSign;
    protected BlockHolder hangingSign;
    protected BlockHolder wallHangingSign;
    protected ItemHolder signItem;
    protected ItemHolder hangingSignItem;

    public WoodSetHolder(SolModContainer mod, String name, Supplier<WoodSet> entrySupplier) {
        super(mod, name, entrySupplier);

        final WoodSet set = this.get();

        sign = mod.register(BlockHolder.class, name + "_sign", () -> new StandingSignBlock(set.passableProperties, set.woodType))
                .withTags(BlockTags.SIGNS, BlockTags.STANDING_SIGNS, BlockTags.WALL_POST_OVERRIDE, BlockTags.MINEABLE_WITH_AXE);
        wallSign = mod.register(BlockHolder.class, name + "_wall_sign", () -> new WallSignBlock(set.passableProperties, set.woodType))
                .withTags(BlockTags.SIGNS, BlockTags.WALL_SIGNS, BlockTags.WALL_POST_OVERRIDE, BlockTags.MINEABLE_WITH_AXE);
        hangingSign = mod.register(BlockHolder.class, name + "_hanging_sign", () -> new CeilingHangingSignBlock(set.passableProperties, set.woodType))
                .withTags(BlockTags.ALL_HANGING_SIGNS, BlockTags.CEILING_HANGING_SIGNS, BlockTags.MINEABLE_WITH_AXE);
        wallHangingSign = mod.register(BlockHolder.class, name + "_wall_hanging_sign", () -> new WallHangingSignBlock(set.passableProperties, set.woodType))
                .withTags(BlockTags.ALL_HANGING_SIGNS, BlockTags.WALL_HANGING_SIGNS, BlockTags.MINEABLE_WITH_AXE);

        strippedLog = mod.register(BlockHolder.class, "stripped_" + name + "_log", () -> new RotatedPillarBlock(set.logProperties))
                .dropsSelf().withFlammability(5, 5)
                .withItem(it -> it.withTags(ItemTags.LOGS_THAT_BURN, set.logTag).withFuel(300))
                .withTags(BlockTags.LOGS_THAT_BURN)
                .withHangingSign(hangingSign, wallHangingSign);
        strippedWood = mod.register(BlockHolder.class, "stripped_" + name + "_wood", () -> new RotatedPillarBlock(set.logProperties))
                .dropsSelf().withFlammability(5, 5).withModel(BlockModel.WOOD)
                .withItem(it -> it.withTags(ItemTags.LOGS_THAT_BURN, set.logTag).withFuel(300))
                .withTags(BlockTags.LOGS_THAT_BURN);
        strippedLog.getBlockSet().put(BlockModel.WOOD, strippedWood);
        log = mod.register(BlockHolder.class, name + "_log", () -> new RotatedPillarBlock(set.logProperties))
                .dropsSelf().withFlammability(5, 5)
                .withItem(it -> it.withTags(ItemTags.LOGS_THAT_BURN, set.logTag).withFuel(300))
                .withTags(BlockTags.LOGS_THAT_BURN)
                .withStripResult(strippedLog);
        wood = mod.register(BlockHolder.class, name + "_wood", () -> new RotatedPillarBlock(set.logProperties))
                .dropsSelf().withFlammability(5, 5).withModel(BlockModel.WOOD)
                .withItem(it -> it.withTags(ItemTags.LOGS_THAT_BURN, set.logTag).withFuel(300))
                .withTags(BlockTags.LOGS_THAT_BURN)
                .withStripResult(strippedWood);
        log.getBlockSet().put(BlockModel.WOOD, wood);

        planks = mod.register(BlockHolder.class, name + "_planks", () -> new Block(set.planksProperties))
                .withSetPrefix(name)
                .dropsSelf().withTags(BlockTags.PLANKS, BlockTags.MINEABLE_WITH_AXE)
                .withItem(it -> it.withTags(ItemTags.PLANKS))
                .withSlab(it -> it.dropsSelf().withTags(BlockTags.WOODEN_SLABS, BlockTags.MINEABLE_WITH_AXE)
                        .withItem(i -> i.withTags(ItemTags.WOODEN_SLABS)))
                .withStairs(it -> it.dropsSelf().withTags(BlockTags.WOODEN_STAIRS, BlockTags.MINEABLE_WITH_AXE)
                        .withItem(i -> i.withTags(ItemTags.WOODEN_STAIRS)))
                .propagate(it -> it.withFlammability(5, 20))
                .withFence(it -> it.dropsSelf().withTags(BlockTags.WOODEN_FENCES, BlockTags.MINEABLE_WITH_AXE)
                        .withItem(i -> i.withTags(ItemTags.WOODEN_FENCES)))
                .withFenceGate(set.woodType).withFenceGate(it -> it.dropsSelf().withTags(BlockTags.WOODEN_FENCES, BlockTags.MINEABLE_WITH_AXE)
                        .withItem(i -> i.withTags(ItemTags.FENCE_GATES)))
                .withButton(set.setType, 20, true).withButton(it -> it.dropsSelf().withTags(BlockTags.WOODEN_BUTTONS, BlockTags.MINEABLE_WITH_AXE)
                        .withItem(i -> i.withTags(ItemTags.WOODEN_BUTTONS)))
                .withPressurePlate(PressurePlateBlock.Sensitivity.EVERYTHING, set.setType).withPressurePlate(it -> it.dropsSelf().withTags(BlockTags.WOODEN_PRESSURE_PLATES, BlockTags.MINEABLE_WITH_AXE)
                        .withItem(i -> i.withTags(ItemTags.WOODEN_PRESSURE_PLATES)))
                .withSign(sign, wallSign);

        signItem = mod.register(ItemHolder.class, name + "_sign", () -> new SignItem(new Item.Properties(), sign.get(), wallSign.get()))
                .withTags(ItemTags.SIGNS)
                .withFuel(200);
        hangingSignItem = mod.register(ItemHolder.class, name + "_hanging_sign", () -> new HangingSignItem(hangingSign.get(), wallHangingSign.get(), new Item.Properties()))
                .withTags(ItemTags.HANGING_SIGNS)
                .withFuel(200);

        sign.dropsOther(signItem::get);
        wallSign.dropsOther(signItem::get);
        hangingSign.dropsOther(hangingSignItem::get);
        wallHangingSign.dropsOther(hangingSignItem::get);
    }

    /**
     * TODO: creative tab appender
     */
    public void addCreative() {

    }
}
