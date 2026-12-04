package net.lcc.sollib;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.lcc.sollib.api.common.registry.holder.WoodSetHolder;
import net.minecraft.world.item.CreativeModeTabs;

public class SolLibFabric implements ModInitializer, ClientModInitializer {
    @Override
    public void onInitialize() {
        SolLib.init();

        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.BUILDING_BLOCKS).register(entries -> {
            WoodSetHolder wood = SolLib.MOD.getRegistrar(WoodSetHolder.class).get("eden");
            wood.addToBuildingTab(entries::addAfter);
        });
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS).register(entries -> {
            WoodSetHolder wood = SolLib.MOD.getRegistrar(WoodSetHolder.class).get("eden");
            wood.addToFunctionalTab(entries::addAfter);
        });
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void onInitializeClient() {
    }
}
