package it.bitrule.vkits.listener;

import cn.nukkit.Player;
import cn.nukkit.event.EventHandler;
import cn.nukkit.event.Listener;
import it.bitrule.sprinkle.event.KitCanBeClaimedEvent;
import it.bitrule.stray.server.event.PlayerHasSubscriptionEvent;
import it.bitrule.vkits.Main;
import it.bitrule.vkits.factory.PlayerFactory;
import it.bitrule.vkits.player.PlayerInfo;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class KitCanBeReclaimedListener implements Listener {

    private final @NonNull PlayerFactory playerFactory;
    private final @NonNull Main plugin;

    @EventHandler
    public void onKitCanBeReclaimed(@NonNull KitCanBeClaimedEvent ev) {
        Player player = ev.getPlayer();
        if (!player.isOnline()) {
            throw new IllegalArgumentException("Player is not online.");
        }

        String kitName = ev.getKit().getName().toLowerCase();
        if (!kitName.startsWith("vkit")) return;

        PlayerInfo playerInfo = this.playerFactory.findById(player.getLoginChainData().getXUID());
        if (playerInfo == null) {
            throw new IllegalArgumentException("An error occurred while executing this command.");
        }

        PlayerHasSubscriptionEvent playerHasSubscriptionEvent = new PlayerHasSubscriptionEvent(player);
        this.plugin.getServer().getPluginManager().callEvent(playerHasSubscriptionEvent);

        if (!playerHasSubscriptionEvent.hasSubscription()) {
            ev.setCancelled();

            return;
        }

        kitName = kitName.replace("vkit ", "");
        String crateName = this.plugin.getConfig().getString("types." + kitName);
        if (crateName == null || crateName.isBlank()) {
            throw new IllegalArgumentException("Invalid kit name: " + kitName);
        }

        Integer expiresAt = playerInfo.getUnlocked().get(kitName);
        ev.setCancelled(expiresAt == null || System.currentTimeMillis() > expiresAt);
    }
}
