package net.lcc.sollib.datagen;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootTableProvider;
import net.lcc.sollib.api.common.SolRegistries;
import net.lcc.sollib.api.common.registry.data.block.BlockModel;
import net.lcc.sollib.api.common.registry.holder.BlockHolder;

import java.util.Map;

public class SBlockLootTableProvider extends FabricBlockLootTableProvider {
    public SBlockLootTableProvider(FabricDataOutput dataOutput) {
        super(dataOutput);
    }

    @Override
    public void generate() {
        SolRegistries.MOD.iterate(BlockHolder.class, holder -> {
            if (!holder.hasDrop()) return;

            if (holder.getDropCount() == null)
                add(holder.get(), createSilkTouchOnlyTable(holder.getDrop().get()));
            else switch (holder.getModel()) {
                case SLAB -> add(holder.get(), createSlabItemTable(holder.get()));
                case DOOR -> add(holder.get(), createDoorTable(holder.get()));
                default -> add(holder.get(), createSingleItemTable(holder.getDrop().get(), holder.getDropCount()));
            }
        });
    }
}