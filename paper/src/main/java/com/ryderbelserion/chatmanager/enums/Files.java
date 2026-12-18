package com.ryderbelserion.chatmanager.enums;

import com.ryderbelserion.fusion.files.FileManager;
import com.ryderbelserion.fusion.files.enums.FileAction;
import com.ryderbelserion.fusion.files.enums.FileType;
import com.ryderbelserion.fusion.files.exceptions.CustomException;
import com.ryderbelserion.fusion.files.types.YamlCustomFile;
import com.ryderbelserion.fusion.paper.internal.configurate.CommentedConfigurationNode;
import me.h1dd3nxn1nja.chatmanager.ChatManager;
import java.nio.file.Path;
import java.util.Optional;

public enum Files {

    CONFIG("config.yml"),
    MESSAGES("Messages.yml"),
    BANNED_WORDS("bannedwords.yml"),
    BANNED_COMMANDS("bannedcommands.yml"),
    AUTO_BROADCAST("AutoBroadcast.yml");

    private final String fileName;
    private final String strippedName;

    private final ChatManager plugin = ChatManager.get();

    private final Path path = this.plugin.getDataPath();

    private final FileManager fileManager = plugin.getFileManager();

    /**
     * A constructor to build a file
     *
     * @param fileName the name of the file
     */
    Files(final String fileName) {
        this.fileName = fileName;
        this.strippedName = this.fileName.replace(".yml", "");
    }

    public final String getFileName() {
        return this.fileName;
    }

    public final String getStrippedName() {
        return this.strippedName;
    }

    public final CommentedConfigurationNode getConfiguration() {
        final Optional<YamlCustomFile> optional = this.fileManager.getYamlFile(this.path.resolve(this.fileName));

        if (optional.isEmpty()) {
            throw new CustomException("Failed to find file %s".formatted(this.fileName));
        }

        return optional.get().getConfig();
    }

    public void save() {
        this.fileManager.saveFile(this.path.resolve(this.fileName));
    }

    public void reload() {
        this.fileManager.addFile(this.path.resolve(this.fileName), FileType.YAML, consumer -> consumer.addAction(FileAction.RELOAD_FILE));
    }
}