package it.bitrule.vkits.factory;

import it.bitrule.vkits.player.PlayerInfo;
import lombok.NonNull;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class PlayerFactory {

    /**
     * The players that are cached in the factory.
     * The key is the Xbox Live ID of the player.
     * The value is the player info.
     */
    private final @NonNull Map<String, PlayerInfo> players = new ConcurrentHashMap<>();

    /**
     * Find the player by the Xbox Live ID.
     * This method only returns the player if it is cached.
     * @param xuid the Xbox Live ID of the player.
     * @return the player info or null if the player was not found.
     */
    public @Nullable PlayerInfo findById(@NonNull String xuid) {
        return this.players.get(xuid);
    }

    /**
     * Cache the player info in the factory.
     * @param playerInfo the player info to cache.
     */
    public void cache(@NonNull PlayerInfo playerInfo) {
        this.players.put(playerInfo.getIdentifier(), playerInfo);
    }

    /**
     * Deletes the player from the cache.
     * @param xuid the Xbox Live ID of the player.
     * @return the player that was deleted or null if the player was not found.
     */
    public @Nullable PlayerInfo delete(@NonNull String xuid) {
        return this.players.remove(xuid);
    }
}
