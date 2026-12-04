package net.lcc.sollib.datagen;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootTableProvider;
import net.lcc.sollib.api.common.SolRegistries;
import net.lcc.sollib.api.common.registry.holder.BlockHolder;
import net.minecraft.core.HolderLookup;

import java.util.concurrent.CompletableFuture;

public class SBlockLootTableProvider extends FabricBlockLootTableProvider {
    public SBlockLootTableProvider(FabricDataOutput dataOutput, CompletableFuture<HolderLookup.Provider> registryLookup) {
        super(dataOutput, registryLookup);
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