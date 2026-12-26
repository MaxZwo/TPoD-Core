package de.maxzwo.tpodcore;
import org.bukkit.*;import org.bukkit.block.BlockFace;
public final class JumpPads571 {public static boolean isPad(Location location){if(location==null||location.getWorld()==null)return false;String world=location.getWorld().getName();return (world.equalsIgnoreCase("Lobby")||world.equalsIgnoreCase("Ikea"))&&location.getBlock().getType()==Material.LIGHT_WEIGHTED_PRESSURE_PLATE&&location.getBlock().getRelative(BlockFace.DOWN).getType()==Material.GOLD_BLOCK;}}
