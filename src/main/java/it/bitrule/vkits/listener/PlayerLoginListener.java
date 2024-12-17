package it.bitrule.vkits.listener;

import cn.nukkit.Player;
import cn.nukkit.event.EventHandler;
import cn.nukkit.event.Listener;
import cn.nukkit.event.player.PlayerLoginEvent;
import it.bitrule.miwiklark.common.Miwiklark;
import it.bitrule.vkits.factory.PlayerFactory;
import it.bitrule.vkits.player.PlayerInfo;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class PlayerLoginListener implements Listener {

    /**
     * The player factory that is used to cache the player info.
     * Once the player logs in the server the player info is cached.
     * @see PlayerFactory
     */
    private final @NonNull PlayerFactory playerFactory;

    @EventHandler
    public void onPlayerLoginEvent(@NonNull PlayerLoginEvent ev) {
        Player player = ev.getPlayer();
        if (!player.isOnline()) {
            throw new IllegalStateException("Player is not online");
        }

        PlayerInfo playerInfo = Miwiklark.getRepository(PlayerInfo.class)
                .findOne(player.getLoginChainData().getXUID())
                .orElse(new PlayerInfo(player.getLoginChainData().getXUID(), player.getName()));
        if (!playerInfo.getKnownName().equalsIgnoreCase(player.getName())) playerInfo.setKnownName(player.getName());

        this.playerFactory.cache(playerInfo);
    }
}
