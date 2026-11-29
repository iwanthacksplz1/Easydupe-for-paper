package net.spiderboy.easydupepaper;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Item;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Paper port of EasyDupe 1.0.
 * Original condition: a single dropped shulker-box item entity must be
 * adjacent (on any of the six block faces) to an End Rod. Its stack becomes 2.
 */
public final class EasyDupePaper extends JavaPlugin {
    private static final BlockFace[] FACES = {
            BlockFace.NORTH, BlockFace.SOUTH, BlockFace.EAST,
            BlockFace.WEST, BlockFace.UP, BlockFace.DOWN
    };

    @Override
    public void onEnable() {
        getLogger().info("EasyDupe enabled. Drop one shulker box beside an End Rod to duplicate it.");
        Bukkit.getScheduler().runTaskTimer(this, this::checkWorlds, 1L, 1L);
    }

    private void checkWorlds() {
        for (World world : Bukkit.getWorlds()) {
            for (Item itemEntity : world.getEntitiesByClass(Item.class)) {
                if (itemEntity == null || !itemEntity.isValid() || itemEntity.isDead()) {
                    continue;
                }

                ItemStack stack = itemEntity.getItemStack();
                if (stack == null || stack.getAmount() != 1 || !isShulkerBox(stack.getType())) {
                    continue;
                }

                Block itemBlock = itemEntity.getLocation().getBlock();
                for (BlockFace face : FACES) {
                    if (itemBlock.getRelative(face).getType() == Material.END_ROD) {
                        stack.setAmount(2);
                        itemEntity.setItemStack(stack);
                        break;
                    }
                }
            }
        }
    }

    private boolean isShulkerBox(Material material) {
        return material != null && material.isBlock() && material.name().endsWith("_SHULKER_BOX");
    }
}
