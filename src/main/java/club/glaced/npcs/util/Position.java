package club.glaced.npcs.util;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;

/**
 * A location that keeps its world by name, so it survives worlds that are not loaded yet.
 */
public record Position(String world, double x, double y, double z, float yaw, float pitch) {

    public static Position of(Location location) {
        return new Position(location.getWorld().getName(), location.getX(), location.getY(), location.getZ(),
                location.getYaw(), location.getPitch());
    }

    public static Position read(ConfigurationSection section) {
        return new Position(section.getString("world", "world"), section.getDouble("x"), section.getDouble("y"),
                section.getDouble("z"), (float) section.getDouble("yaw"), (float) section.getDouble("pitch"));
    }

    public void write(ConfigurationSection section) {
        section.set("world", world);
        section.set("x", x);
        section.set("y", y);
        section.set("z", z);
        section.set("yaw", yaw);
        section.set("pitch", pitch);
    }

    /**
     * The Bukkit location, or {@code null} while the world is not loaded.
     */
    public Location toLocation() {
        World loaded = Bukkit.getWorld(world);
        return loaded == null ? null : new Location(loaded, x, y, z, yaw, pitch);
    }

    public Position add(double dx, double dy, double dz) {
        return new Position(world, x + dx, y + dy, z + dz, yaw, pitch);
    }

    public double distanceSquared(Location location) {
        double dx = x - location.getX();
        double dy = y - location.getY();
        double dz = z - location.getZ();
        return dx * dx + dy * dy + dz * dz;
    }

    public boolean isIn(World other) {
        return other != null && other.getName().equals(world);
    }

    public int chunkX() {
        return (int) Math.floor(x) >> 4;
    }

    public int chunkZ() {
        return (int) Math.floor(z) >> 4;
    }
}
