package com.playerpicked.welcomer.config;

import dev.dejvokep.boostedyaml.YamlDocument;
import dev.dejvokep.boostedyaml.block.implementation.Section;
import dev.dejvokep.boostedyaml.settings.dumper.DumperSettings;
import dev.dejvokep.boostedyaml.settings.general.GeneralSettings;
import dev.dejvokep.boostedyaml.settings.loader.LoaderSettings;
import dev.dejvokep.boostedyaml.settings.updater.UpdaterSettings;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.function.Supplier;

@SuppressWarnings({"unchecked", "unused"})
public class Config {
    private final ReadWriteLock lock = new ReentrantReadWriteLock();
    private YamlDocument configuration;

    public Config(File file) {
        this(file, null);
    }

    public Config(File file, InputStream defaults) {
        this(file, defaults, GeneralSettings.DEFAULT, LoaderSettings.DEFAULT, DumperSettings.DEFAULT, UpdaterSettings.DEFAULT);
    }

    public Config(File file, InputStream defaults, GeneralSettings generalSettings, LoaderSettings loaderSettings, DumperSettings dumperSettings, UpdaterSettings updaterSettings) {
        try (InputStream stream = defaults) {
            configuration = YamlDocument.create(file, stream, generalSettings, loaderSettings, dumperSettings, updaterSettings);
        } catch (Exception ignored) {}
    }

    public <T> T get(String route) {
        return read(() -> (T) configuration.get(route));
    }

    public <T> T get(String route, T def) {
        return read(() -> (T) configuration.get(route, def));
    }

    public void set(String key, Object value) {
        write(() -> configuration.set(key, value));
    }

    public void remove(String key) {
        write(() -> configuration.remove(key));
    }

    public boolean getBoolean(String key) {
        return read(() -> configuration.getBoolean(key));
    }

    public String getString(String key) {
        return read(() -> configuration.getString(key));
    }

    public int getInt(String key) {
        return read(() -> configuration.getInt(key));
    }

    public int getInt(String key, int def) {
        return read(() -> configuration.getInt(key, def));
    }

    public List<Integer> getIntList(String key) {
        return read(() -> configuration.getIntList(key));
    }

    public List<Integer> getIntList(String key, List<Integer> def) {
        return read(() -> configuration.getIntList(key, def));
    }

    public long getLong(String key) {
        return read(() -> configuration.getLong(key));
    }

    public long getLong(String key, long def) {
        return read(() -> configuration.getLong(key, def));
    }

    public List<String> getStringList(String key) {
        return getList(key);
    }

    public List<String> getStringList(String key, List<String> def) {
        return getList(key, def);
    }

    public <T> List<T> getList(String key) {
        return read(() -> (List<T>) copy(configuration.getList(key)));
    }

    public <T> List<T> getList(String key, List<T> def) {
        return read(() -> (List<T>) copy(configuration.getList(key, def)));
    }

    public double getDouble(String key) {
        return read(() -> configuration.getDouble(key));
    }

    public double getDouble(String key, double def) {
        return read(() -> configuration.getDouble(key, def));
    }

    public float getDouble(String key, float def) {
        return read(() -> configuration.getFloat(key, def));
    }

    public String getString(String key, String def) {
        return read(() -> configuration.getString(key, def));
    }

    public boolean getBoolean(String key, boolean def) {
        return read(() -> configuration.getBoolean(key, def));
    }

    public float getFloat(String key) {
        return read(() -> configuration.getFloat(key));
    }

    public float getFloat(String key, float def) {
        return read(() -> configuration.getFloat(key, def));
    }

    public <T, U> List<Map<T, U>> getMapList(String key) {
        return read(() -> {
            List<Map<T, U>> listMap = new ArrayList<>();
            List<Map<?, ?>> list = configuration.getMapList(key);

            for (Map<?, ?> map : list) {
                HashMap<T, U> hashMap = new HashMap<>();
                map.forEach((k, v) -> hashMap.put((T) k, (U) v));

                listMap.add(hashMap);
            }

            return listMap;
        });
    }

    public Section getSection(String key) {
        return read(() -> configuration.getSection(key));
    }

    public <T> Optional<T> getOptional(String key) {
        return read(() -> (Optional<T>) configuration.getOptional(key));
    }

    public Set<String> getKeys(boolean deep) {
        return read(() -> Set.copyOf(configuration.getRoutesAsStrings(deep)));
    }

    public void reload() {
        write(() -> {
            try {
                configuration.reload();
            } catch (Exception ignored) {}
        });
    }

    public void save() {
        write(() -> {
            try {
                configuration.save();
            } catch (IOException ignored) {}
        });
    }

    public YamlDocument getBackingDocument() {
        return this.configuration;
    }

    private List<?> copy(List<?> list) {
        return list == null ? null : new ArrayList<>(list);
    }

    private <T> T read(Supplier<T> supplier) {
        lock.readLock().lock();
        try {
            return supplier.get();
        } finally {
            lock.readLock().unlock();
        }
    }

    private void write(Runnable runnable) {
        lock.writeLock().lock();
        try {
            runnable.run();
        } finally {
            lock.writeLock().unlock();
        }
    }
}