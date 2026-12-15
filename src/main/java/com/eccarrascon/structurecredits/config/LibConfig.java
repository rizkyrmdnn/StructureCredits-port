package com.eccarrascon.structurecredits.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public class LibConfig<T> {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private final Path configPath;
    private final Class<T> configClass;
    private final Logger logger;
    private T config;

    public LibConfig(String fileName, Class<T> configClass, Logger logger) {
        this.configPath = FabricLoader.getInstance().getConfigDir().resolve(fileName);
        this.configClass = configClass;
        this.logger = logger;
        load();
    }

    public T get() {
        return config;
    }

    public void load() {
        if (Files.exists(configPath)) {
            try (Reader reader = Files.newBufferedReader(configPath)) {
                T loaded = GSON.fromJson(reader, configClass);
                if (loaded != null) {
                    this.config = loaded;
                    return;
                }
            } catch (Exception e) {
                logger.error("Failed to load config {}, using defaults", configPath, e);
            }
        }
        try {
            this.config = configClass.getDeclaredConstructor().newInstance();
        } catch (Exception e) {
            throw new RuntimeException("Failed to instantiate config class " + configClass.getName(), e);
        }
        save();
    }

    public void save() {
        try {
            Files.createDirectories(configPath.getParent());
            try (Writer writer = Files.newBufferedWriter(configPath)) {
                GSON.toJson(config, writer);
            }
        } catch (IOException e) {
            logger.error("Failed to save config {}", configPath, e);
        }
    }
}
