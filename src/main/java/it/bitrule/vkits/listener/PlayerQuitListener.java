package it.bitrule.vkits.listener;

import cn.nukkit.event.EventHandler;
import cn.nukkit.event.Listener;
import cn.nukkit.event.player.PlayerQuitEvent;
import it.bitrule.miwiklark.common.Miwiklark;
import it.bitrule.vkits.factory.PlayerFactory;
import it.bitrule.vkits.player.PlayerInfo;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class PlayerQuitListener implements Listener {

    /**
     * The player factory that is used to cache the player info.
     * Once the player quits the server the player info is saved to the database.
     * @see PlayerFactory
     */
    private final PlayerFactory playerFactory;

    @EventHandler
    public void onPlayerQuitEvent(@NonNull PlayerQuitEvent ev) {
        PlayerInfo playerInfo = this.playerFactory.delete(ev.getPlayer().getLoginChainData().getXUID());
        if (playerInfo == null) return;

        // Save the player info to the database.
        Miwiklark.getRepository(PlayerInfo.class).save(playerInfo);
    }
}
