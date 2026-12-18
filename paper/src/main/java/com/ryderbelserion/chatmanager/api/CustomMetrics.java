package com.ryderbelserion.chatmanager.api;

import com.ryderbelserion.chatmanager.enums.Files;
import com.ryderbelserion.fusion.paper.internal.configurate.CommentedConfigurationNode;
import me.h1dd3nxn1nja.chatmanager.ChatManager;
import org.bstats.bukkit.Metrics;
import org.bstats.charts.SimplePie;

public class CustomMetrics {

    private final ChatManager plugin = ChatManager.get();

    private final Metrics metrics;

    public CustomMetrics() {
        this.metrics = new Metrics(this.plugin, 3291);
    }

    public void start() {
        CommentedConfigurationNode config = Files.CONFIG.getConfiguration();

        addCustomChart(new SimplePie("chat_format", () -> String.valueOf(config.node("Chat_Format", "Enable").getBoolean(false))));

        addCustomChart(new SimplePie("chat_radius", () -> String.valueOf(config.node("Chat_Radius", "Enable").getBoolean(false))));

        addCustomChart(new SimplePie("per_world_chat", () -> String.valueOf(config.node("Per_World_Chat", "Enable").getBoolean(false))));
    }

    public void addCustomChart(final SimplePie pie) {
        this.metrics.addCustomChart(pie);
    }

    public void close() {
        this.metrics.shutdown();
    }
}