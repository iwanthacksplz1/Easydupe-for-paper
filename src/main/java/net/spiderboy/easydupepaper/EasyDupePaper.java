package net.spiderboy.easydupepaper;

import java.util.List;
import java.util.logging.Logger;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.BlockState;
import org.bukkit.block.ShulkerBox;
import org.bukkit.entity.Item;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPistonExtendEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BlockStateMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;

public final class EasyDupePaper extends JavaPlugin implements Listener {
    private Logger log;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        log = getLogger();
        getServer().getPluginManager().registerEvents(this, this);
        log.info("EasyDupe enabled. Diagnostic detection is active.");
        log.info("Debug logging: " + getConfig().getBoolean("debug", true));
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
    public void onPistonExtend(BlockPistonExtendEvent event) {
        if (!getConfig().getBoolean("enabled", true)) return;

        boolean debug = getConfig().getBoolean("debug", true);
        if (event.isCancelled()) {
            if (debug) log.info("[Debug] Ignored cancelled piston extension at " + describe(event.getBlock()));
            return;
        }

        BlockFace direction = event.getDirection();
        List<Block> movedBlocks = event.getBlocks();
        if (debug) {
            log.info("[Debug] Piston extension: piston=" + describe(event.getBlock())
                    + ", type=" + event.getBlock().getType()
                    + ", direction=" + direction
                    + ", moved-block-count=" + movedBlocks.size());
            for (Block moved : movedBlocks) {
                log.info("[Debug] Moved block: " + moved.getType() + " at " + describe(moved));
            }
        }

        for (Block moved : movedBlocks) {
            if (moved.getType() != Material.END_ROD) continue;

            Block target = moved.getRelative(direction);
            if (debug) {
                log.info("[Debug] Found End Rod at " + describe(moved)
                        + "; block beyond it is " + target.getType() + " at " + describe(target));
            }

            if (!isShulkerBox(target.getType())) continue;
            BlockState state = target.getState();
            if (!(state instanceof ShulkerBox shulker)) {
                if (debug) log.warning("[Debug] Target material looked like a Shulker Box, but its state was not ShulkerBox.");
                continue;
            }

            ItemStack firstCopy = createShulkerItem(target.getType(), shulker);
            if (firstCopy == null) {
                log.warning("Could not copy Shulker Box data; leaving the block untouched.");
                return;
            }
            ItemStack secondCopy = firstCopy.clone();

            Material shulkerMaterial = target.getType();
            String shulkerLocation = describe(target);
            Location dropLocation = target.getLocation().add(0.5, 0.5, 0.5);
            target.setType(Material.AIR, false);
            Item first = target.getWorld().dropItem(dropLocation, firstCopy);
            Item second = target.getWorld().dropItem(dropLocation, secondCopy);
            first.setVelocity(new Vector(0, 0, 0));
            second.setVelocity(new Vector(0, 0, 0));

            log.info("Duplicated " + shulkerMaterial + " at " + shulkerLocation + ".");
            return;
        }

        if (debug) log.info("[Debug] No End Rod + Shulker Box match found in this piston event.");
    }

    private ItemStack createShulkerItem(Material material, ShulkerBox source) {
        ItemStack item = new ItemStack(material, 1);
        ItemMeta rawMeta = item.getItemMeta();
        if (!(rawMeta instanceof BlockStateMeta meta)) return null;
        BlockState rawState = meta.getBlockState();
        if (!(rawState instanceof ShulkerBox destination)) return null;

        Inventory destinationInventory = destination.getInventory();
        destinationInventory.setContents(source.getInventory().getContents());
        destination.setCustomName(source.getCustomName());
        meta.setBlockState(destination);
        item.setItemMeta(meta);
        return item;
    }

    private boolean isShulkerBox(Material material) {
        // The uncolored vanilla Shulker Box is named exactly SHULKER_BOX,
        // while colored variants are named PURPLE_SHULKER_BOX, etc.
        return material == Material.SHULKER_BOX
                || material.name().endsWith("_SHULKER_BOX");
    }

    private String describe(Block block) {
        return block.getWorld().getName() + " " + block.getX() + "," + block.getY() + "," + block.getZ();
    }
}
