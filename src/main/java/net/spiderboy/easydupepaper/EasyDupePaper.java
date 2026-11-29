package net.spiderboy.easydupepaper;

import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.ShulkerBox;
import org.bukkit.block.BlockState;
import org.bukkit.entity.Item;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPistonExtendEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BlockStateMeta;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;

/**
 * EasyDupe Paper port. The trigger is a piston extension that moves an End Rod
 * toward a shulker box, with the shulker box occupying the next block in the
 * piston movement direction. The shulker's complete block-state inventory is
 * copied into the dropped item before the original block is removed.
 */
public final class EasyDupePaper extends JavaPlugin implements Listener {

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
        getLogger().info("EasyDupe enabled.");
    }

    @EventHandler(ignoreCancelled = true)
    public void onPistonExtend(BlockPistonExtendEvent event) {
        if (!getConfig().getBoolean("enabled", true)) return;

        BlockFace pushDirection = event.getDirection();
        List<Block> movedBlocks = event.getBlocks();

        for (Block moved : movedBlocks) {
            if (moved.getType() != Material.END_ROD) continue;

            // The End Rod is being pushed toward the shulker box.
            Block target = moved.getRelative(pushDirection);
            if (!isShulkerBox(target.getType())) continue;

            if (!(target.getState() instanceof ShulkerBox shulkerState)) continue;

            ItemStack duplicatedBox = createShulkerItem(target.getType(), shulkerState);
            if (duplicatedBox == null) {
                getLogger().warning("Could not copy shulker box data; leaving the block untouched.");
                return;
            }

            // Remove the original block and drop two identical, fully populated boxes.
            // The item meta stores the ShulkerBox block state, including its inventory.
            target.setType(Material.AIR, false);
            Item dropped = target.getWorld().dropItemNaturally(
                    target.getLocation().add(0.5, 0.5, 0.5), duplicatedBox);
            dropped.setVelocity(dropped.getVelocity().multiply(0));

            ItemStack secondCopy = duplicatedBox.clone();
            target.getWorld().dropItemNaturally(
                    target.getLocation().add(0.5, 0.5, 0.5), secondCopy);
            return;
        }
    }

    private ItemStack createShulkerItem(Material material, ShulkerBox sourceState) {
        ItemStack result = new ItemStack(material, 1);
        if (!(result.getItemMeta() instanceof BlockStateMeta meta)) return null;

        BlockState itemState = meta.getBlockState();
        if (!(itemState instanceof ShulkerBox itemShulker)) return null;

        itemShulker.getInventory().setContents(sourceState.getInventory().getContents());
        itemShulker.setCustomName(sourceState.getCustomName());
        meta.setBlockState(itemShulker);
        result.setItemMeta(meta);
        return result;
    }

    private boolean isShulkerBox(Material material) {
        return material.name().endsWith("_SHULKER_BOX");
    }
}
