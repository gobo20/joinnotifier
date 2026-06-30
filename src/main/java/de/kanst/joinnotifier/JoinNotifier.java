package de.kanst.joinnotifier;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.geysermc.floodgate.api.FloodgateApi;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.time.Instant;

public class JoinNotifier extends JavaPlugin implements Listener {

    private FloodgateApi floodgateApi;
    private String webhookUrl;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        webhookUrl = getConfig().getString("discord-webhook", "");
        if (Bukkit.getPluginManager().getPlugin("floodgate")!= null) {
            floodgateApi = FloodgateApi.getInstance();
        }
        Bukkit.getPluginManager().registerEvents(this, this);
        getLogger().info("JoinNotifier v1.1.0 aktiviert - Webhook: " + (!webhookUrl.isEmpty()));
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        final Player player = e.getPlayer();
        final String name = player.getName();
        final String uuid = player.getUniqueId().toString();
        final String ip = player.getAddress()!= null? player.getAddress().getAddress().getHostAddress() : "unknown";
        final boolean isBedrock = floodgateApi!= null && floodgateApi.isFloodgatePlayer(player.getUniqueId());
        final String platform = isBedrock? "Bedrock" : "Java";

        Bukkit.getScheduler().runTaskAsynchronously(this, () -> sendWebhook(name, uuid, ip, platform));
    }

    private void sendWebhook(String name, String uuid, String ip, String platform) {
        if (webhookUrl == null || webhookUrl.isEmpty() || webhookUrl.contains("DEINE")) return;
        try {
            String json = "{\"embeds\":[{\"title\":\"✅ Spieler beigetreten\",\"color\":3066993,\"fields\":[{\"name\":\"Name\",\"value\":\"" + name + "\",\"inline\":true},{\"name\":\"Plattform\",\"value\":\"" + platform + "\",\"inline\":true},{\"name\":\"IP\",\"value\":\"" + ip + "\",\"inline\":true},{\"name\":\"UUID\",\"value\":\"" + uuid + "\"}],\"timestamp\":\"" + Instant.now() + "\"}]}";
            HttpURLConnection con = (HttpURLConnection) new URL(webhookUrl).openConnection();
            con.setRequestMethod("POST");
            con.setDoOutput(true);
            con.setRequestProperty("Content-Type", "application/json");
            try (OutputStream os = con.getOutputStream()) {
                os.write(json.getBytes(StandardCharsets.UTF_8));
            }
            con.getResponseCode();
        } catch (Exception ex) {
            getLogger().warning("Webhook Fehler: " + ex.getMessage());
        }
    }
}
