package net.star.globalbonus;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.plugin.messaging.PluginMessageListener;
import com.google.common.io.ByteArrayDataInput;
import com.google.common.io.ByteArrayDataOutput;
import com.google.common.io.ByteStreams;

import java.util.HashSet;
import java.util.Set;

public class GlobalBonus extends JavaPlugin implements PluginMessageListener {

    private int globalBonus = 0;
    private static final String CHANNEL = "BungeeCord";

    @Override
    public void onEnable() {
        Bukkit.getMessenger().registerOutgoingPluginChannel(this, CHANNEL);
        Bukkit.getMessenger().registerIncomingPluginChannel(this, CHANNEL, this);
        getLogger().info("GlobalBonus enabled.");
    }

    @Override
    public void onDisable() {
        Bukkit.getMessenger().unregisterOutgoingPluginChannel(this, CHANNEL);
        Bukkit.getMessenger().unregisterIncomingPluginChannel(this, CHANNEL, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!command.getName().equalsIgnoreCase("gb")) return false;
        if (args.length == 0) {
            sender.sendMessage("§eCurrent global bonus: §f" + globalBonus);
            return true;
        }
        int add;
        try {
            add = Integer.parseInt(args[0]);
        } catch (NumberFormatException e) {
            sender.sendMessage("§cNot a number.");
            return true;
        }
        if (add <= 0) {
            sender.sendMessage("§cMust be > 0.");
            return true;
        }
        globalBonus += add;
        sender.sendMessage("§aAdded §f" + add + " §aglobal fake players. Total: §f" + globalBonus);

        // Broadcast to proxy
        if (!Bukkit.getOnlinePlayers().isEmpty()) {
            Player p = Bukkit.getOnlinePlayers().iterator().next();
            ByteArrayDataOutput out = ByteStreams.newDataOutput();
            out.writeUTF("Forward");
            out.writeUTF("ALL");
            out.writeUTF("GlobalBonus");
            out.writeUTF(String.valueOf(globalBonus));
            p.sendPluginMessage(this, CHANNEL, out.toByteArray());
        }
        return true;
    }

    @Override
    public void onPluginMessageReceived(String channel, Player player, byte[] message) {
        if (!channel.equals(CHANNEL)) return;
        ByteArrayDataInput in = ByteStreams.newDataInput(message);
        String sub = in.readUTF();
        if (sub.equals("GlobalBonus")) {
            globalBonus = Integer.parseInt(in.readUTF());
            getLogger().info("Synced global bonus from network: " + globalBonus);
        }
    }

    public int getGlobalBonus() {
        return globalBonus;
    }
}
