package net.lcc.sollib.api.common.registry.holder;

import net.lcc.sollib.api.common.registry.Holder;
import net.lcc.sollib.api.common.registry.SolModContainer;
import net.lcc.sollib.api.common.registry.data.block.BlockModel;
import net.lcc.sollib.mixin.access.DoorBlockAccessor;
import net.lcc.sollib.mixin.access.TrapDoorBlockAccessor;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.*;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;

import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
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
    protected BlockHolder door;
    protected BlockHolder trapdoor;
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

        door = mod.register(BlockHolder.class, name + "_door", () -> DoorBlockAccessor.create(set.planksProperties, BlockSetType.OAK))
                .withTags(BlockTags.WOODEN_DOORS, BlockTags.MINEABLE_WITH_AXE)
                .withItem(it -> it.withTags(ItemTags.WOODEN_DOORS))
                .withModel(BlockModel.DOOR).cutout()
                .dropsSelf();
        trapdoor = mod.register(BlockHolder.class, name + "_trapdoor", () -> TrapDoorBlockAccessor.create(set.planksProperties, BlockSetType.OAK))
                .withTags(BlockTags.WOODEN_TRAPDOORS, BlockTags.MINEABLE_WITH_AXE)
                .withItem(it -> it.withTags(ItemTags.WOODEN_TRAPDOORS))
                .withModel(BlockModel.TRAPDOOR).cutout()
                .dropsSelf();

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

    public BlockHolder getLog() {
        return this.log;
    }

    public BlockHolder getWood() {
        return this.wood;
    }

    public BlockHolder getStrippedLog() {
        return this.strippedLog;
    }

    public BlockHolder getStrippedWood() {
        return this.strippedWood;
    }

    public BlockHolder getPlanks() {
        return this.planks;
    }

    public BlockHolder getStairs() {
        return this.planks.getStairs();
    }

    public BlockHolder getSlab() {
        return this.planks.getSlab();
    }

    public BlockHolder getFence() {
        return this.planks.getFence();
    }

    public BlockHolder getFenceGate() {
        return this.planks.getFenceGate();
    }

    public BlockHolder getDoor() {
        return this.door;
    }

    public BlockHolder getTrapdoor() {
        return this.trapdoor;
    }

    public BlockHolder getPressurePlate() {
        return this.planks.getPressurePlate();
    }

    public BlockHolder getButton() {
        return this.planks.getButton();
    }

    public ItemHolder getSign() {
        return this.signItem;
    }

    public ItemHolder getHangingSign() {
        return this.hangingSignItem;
    }


    /**
     * Adds every 'building' block from the set to a creative tab <br/>
     * On Fabric, give it FabricItemGroupEntries::addAfter <br/>
     * I don't know what the equivalent method is called on Forge, but I know it exists
     */
    public void addToBuildingTab(BiConsumer<ItemStack, ItemStack> adder) {
        AtomicReference<ItemStack> last = new AtomicReference<>(Items.WARPED_BUTTON.getDefaultInstance());
        Consumer<Supplier<ItemLike>> add = getter -> {
            ItemStack stack = getter.get().asItem().getDefaultInstance();
            adder.accept(last.get(), stack);
            last.set(stack);
        };

        add.accept(this.getLog()::get);
        add.accept(this.getWood()::get);
        add.accept(this.getStrippedLog()::get);
        add.accept(this.getStrippedWood()::get);
        add.accept(this.getPlanks()::get);
        add.accept(this.getStairs()::get);
        add.accept(this.getSlab()::get);
        add.accept(this.getFence()::get);
        add.accept(this.getFenceGate()::get);
        add.accept(this.getDoor()::get);
        add.accept(this.getTrapdoor()::get);
        add.accept(this.getPressurePlate()::get);
        add.accept(this.getButton()::get);
    }

    /**
     * Adds every 'functional' block from the set to a creative tab <br/>
     * On Fabric, give it FabricItemGroupEntries::addAfter <br/>
     * I don't know what the equivalent method is called on Forge, but I know it exists
     */
    public void addToFunctionalTab(BiConsumer<ItemStack, ItemStack> adder) {
        AtomicReference<ItemStack> last = new AtomicReference<>(Items.WARPED_HANGING_SIGN.getDefaultInstance());
        Consumer<Supplier<ItemLike>> add = getter -> {
            ItemStack stack = getter.get().asItem().getDefaultInstance();
            adder.accept(last.get(), stack);
            last.set(stack);
        };

        add.accept(this.getSign()::get);
        add.accept(this.getHangingSign()::get);
    }
}
