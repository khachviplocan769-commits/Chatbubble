package com.example.chatbubble;

import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.entity.Display;
import org.bukkit.entity.Player;
import org.bukkit.entity.TextDisplay;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Transformation;
import org.joml.AxisAngle4f;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ChatBubble extends JavaPlugin implements Listener {

    private static final int DURATION_TICKS = 100; // 5 giây
    private static final float HEIGHT = 0.5f;      // độ cao so với đầu

    private final Map<UUID, TextDisplay> bubbles = new HashMap<>();
    private final Map<UUID, BukkitTask> timers = new HashMap<>();

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public void onDisable() {
        new HashMap<>(bubbles).keySet().forEach(this::remove);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onChat(AsyncChatEvent e) {
        Player p = e.getPlayer();
        String msg = PlainTextComponentSerializer.plainText().serialize(e.message());
        Bukkit.getScheduler().runTask(this, () -> show(p, msg));
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        remove(e.getPlayer().getUniqueId());
    }

    private void show(Player p, String msg) {
        if (!p.isOnline()) return;
        UUID id = p.getUniqueId();
        remove(id);

        TextDisplay d = p.getWorld().spawn(p.getLocation(), TextDisplay.class, t -> {
            t.text(Component.text(msg));
            t.setBillboard(Display.Billboard.CENTER);
            t.setLineWidth(200);
            t.setBackgroundColor(Color.fromARGB(120, 0, 0, 0));
            t.setSeeThrough(false);
            t.setPersistent(false);
            t.setTransformation(new Transformation(
                    new Vector3f(0, HEIGHT, 0),
                    new AxisAngle4f(),
                    new Vector3f(1, 1, 1),
                    new AxisAngle4f()));
        });

        p.addPassenger(d);
        p.hideEntity(this, d);
        bubbles.put(id, d);
        timers.put(id, Bukkit.getScheduler().runTaskLater(this, () -> remove(id), DURATION_TICKS));
    }

    private void remove(UUID id) {
        BukkitTask t = timers.remove(id);
        if (t != null) t.cancel();
        TextDisplay d = bubbles.remove(id);
        if (d != null) d.remove();
    }
                                                                        }
