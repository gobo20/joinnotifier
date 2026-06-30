package de.kanst.joinnotifier;

import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

public class JoinNotifier extends JavaPlugin implements Listener {

    private String webhookUrl;
    private ZoneId zone;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        webhookUrl = getConfig().getString("webhook-url", "");
        zone = ZoneId.of(getConfig().getString("timezone", "Europe/Berlin"));

        if (webhookUrl.isEmpty() || webhookUrl.contains("DEINE_WEBHOOK")) {
            getLogger().warning("Bitte trage deine Discord-Webhook-URL in plugins/JoinNotifier/config.yml ein!");
        }

        Bukkit.getPluginManager().registerEvents(this, this);
        getLogger().info("JoinNotifier aktiv!");
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        if (webhookUrl.isEmpty()) return;

        var player = e.getPlayer();
        String name = player.getName();
        UUID uuid = player.getUniqueId();

        String edition = "Java";
        try {
            Class<?> apiClass = Class.forName("org.geysermc.floodgate.api.FloodgateApi");
            Object api = apiClass.getMethod("getInstance").invoke(null);
            boolean isBedrock = (boolean) apiClass.getMethod("isFloodgatePlayer", UUID.class).invoke(api, uuid);
            if (isBedrock) edition = "Bedrock";
        } catch (Exception ignored) {}

        String time = ZonedDateTime.now(zone)
               .format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss"));

        String avatar = "https://crafatar.com/avatars/" + uuid + "?size=128&overlay";

        Bukkit.getScheduler().runTaskAsynchronously(this, () ->
                sendWebhook(name, uuid.toString(), edition, time, avatar)
        );
    }

    private void sendWebhook(String name, String uuid, String edition, String time, String avatar) {
        try {
            String json = "{\n" +
              "  \"embeds\": [{\n" +
              "    \"title\": \"Spieler beigetreten\",\n" +
              "    \"color\": 5814783,\n" +
              "    \"thumbnail\": {\"url\": \"" + avatar + "\"},\n" +
              "    \"fields\": [\n" +
              "      {\"name\": \"Username\", \"value\": \"" + name + "\", \"inline\": true},\n" +
              "      {\"name\": \"UUID\", \"value\": \"" + uuid + "\", \"inline\": true},\n" +
              "      {\"name\": \"Edition\", \"value\": \"" + edition + "\", \"inline\": true},\n" +
              "      {\"name\": \"Zeit\", \"value\": \"" + time + "\", \"inline\": false}\n" +
              "    ],\n" +
              "    \"timestamp\": \"" + java.time.Instant.now().toString() + "\"\n" +
              "  }]\n" +
              "}";

            HttpURLConnection con = (HttpURLConnection) new URL(webhookUrl).openConnection();
            con.setRequestMethod("POST");
            con.setRequestProperty("Content-Type", "application/json");
            con.setRequestProperty("User-Agent", "JoinNotifier");
            con.setDoOutput(true);

            try (OutputStream os = con.getOutputStream()) {
                os.write(json.getBytes(StandardCharsets.UTF_8));
            }
            con.getInputStream().close();
        } catch (Exception ex) {
            getLogger().warning("Webhook fehlgeschlagen: " + ex.getMessage());
        }
    }
}
