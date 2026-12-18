package com.ryderbelserion.chatmanager.plugins.papi;

import com.ryderbelserion.fusion.api.objects.FusionKey;
import com.ryderbelserion.fusion.kyori.api.constants.ModSupport;
import com.ryderbelserion.fusion.kyori.api.mods.ModRegistry;
import com.ryderbelserion.fusion.kyori.api.mods.objects.Mod;
import me.h1dd3nxn1nja.chatmanager.ChatManager;

public class PlaceholderAPISupport extends Mod {

    private final ChatManager plugin = ChatManager.get();

    private final ModRegistry modManager = this.plugin.getModManager();

    private PlaceholderAPIExpansion expansion;

    public PlaceholderAPISupport() {
        super(new FusionKey("chatmanager", "Vault"));
    }

    @Override
    public void init() {
        if (isEnabled()) {
            this.expansion = new PlaceholderAPIExpansion();
            this.expansion.register();
        }
    }

    public void stop() {
        if (this.expansion != null) {
            this.expansion.unregister();
        }
    }

    @Override
    public boolean isEnabled() {
        return this.modManager.getMod(ModSupport.placeholder_api).isEnabled();
    }
}