package com.eccarrascon.structurecredits;

import com.eccarrascon.structurecredits.config.LibConfig;
import com.eccarrascon.structurecredits.event.DisplayNameClient;
import com.eccarrascon.structurecredits.network.StructureCreditsNet;
import com.eccarrascon.structurecredits.registry.KeyMapRegistry;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

import static com.eccarrascon.structurecredits.api.StructureCreditsAPI.flushPendingMappings;

public class StructureCreditsClient {

    public static LibConfig<ConfigData> CONFIG;
    public static ConfigData CONFIG_VALUES;

    public static void onInitializeClient() {
        CONFIG = new LibConfig<>(
                "structurecredits-config.json",
                ConfigData.class,
                StructureCredits.LOGGER
        );

        CONFIG_VALUES = CONFIG.get();

        flushPendingMappings();

        DisplayNameClient displayNameClient = new DisplayNameClient();
        ClientTickEvents.END_CLIENT_TICK.register(displayNameClient::tick);

        ClientPlayNetworking.registerGlobalReceiver(StructureCreditsNet.StructureNamePayload.TYPE, (payload, context) -> {
            String structureName = payload.structureName();
            context.client().execute(() -> {
                DisplayNameClient.updateStructureName(structureName, true);
            });
        });
    }

    public static void onInitializeRegisterKey() {
        KeyMapRegistry keyMapRegistry = KeyMapRegistry.getInstance();

        KeyMappingHelper.registerKeyMapping(keyMapRegistry.getDeactivateMsgKeyMapping());
        KeyMappingHelper.registerKeyMapping(keyMapRegistry.getShowAgainMsgKeyMapping());
        KeyMappingHelper.registerKeyMapping(keyMapRegistry.getDontShowMsgKeyMapping());
    }
}
