package club.glaced.npcs.storage;

import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * A YAML file written atomically, off the server thread and always in the order the saves were made.
 */
final class YamlStore implements AutoCloseable {

    private static final long CLOSE_TIMEOUT_SECONDS = 10;

    private final Path file;
    private final Logger logger;
    private final ExecutorService writer;

    YamlStore(File file, Logger logger) {
        this.file = file.toPath();
        this.logger = logger;
        this.writer = Executors.newSingleThreadExecutor(task -> {
            Thread thread = new Thread(task, "GlacedNPCs-" + file.getName());
            thread.setDaemon(true);
            return thread;
        });
    }

    YamlConfiguration read() {
        YamlConfiguration yaml = new YamlConfiguration();
        if (!Files.exists(file)) return yaml;
        try {
            yaml.load(file.toFile());
        } catch (IOException | InvalidConfigurationException exception) {
            logger.log(Level.SEVERE, "Could not read " + file.getFileName() + ", starting empty", exception);
        }
        return yaml;
    }

    /**
     * Serialises now, on the calling thread, and writes in the background.
     */
    void write(YamlConfiguration yaml) {
        String content = yaml.saveToString();
        writer.execute(() -> writeContent(content));
    }

    void writeNow(YamlConfiguration yaml) {
        writeContent(yaml.saveToString());
    }

    @Override
    public void close() {
        writer.shutdown();
        try {
            if (!writer.awaitTermination(CLOSE_TIMEOUT_SECONDS, TimeUnit.SECONDS)) writer.shutdownNow();
        } catch (InterruptedException exception) {
            writer.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    private void writeContent(String content) {
        try {
            Files.createDirectories(file.getParent());
            Path temporary = file.resolveSibling(file.getFileName() + ".tmp");
            Files.writeString(temporary, content, StandardCharsets.UTF_8);
            try {
                Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException exception) {
            logger.log(Level.SEVERE, "Could not save " + file.getFileName(), exception);
        }
    }
}
