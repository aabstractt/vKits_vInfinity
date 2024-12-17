package it.bitrule.vkits.player;

import com.google.gson.annotations.SerializedName;
import it.bitrule.miwiklark.common.repository.model.IModel;
import lombok.Data;
import lombok.NonNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

@Data
public class PlayerInfo implements IModel {

    /**
     * The identifier is the unique identifier of the player.
     * on bedrock edition this is the Xbox Live ID (XUID).
     */
    @SerializedName("_id")
    private final @NonNull String identifier;
    /**
     * This is the name of the player that is known to the server.
     */
    @SerializedName("known_name")
    private @NonNull String knownName;
    /**
     * The last time the player used the vkits command.
     * if the player has never used the command this will be null.
     */
    private @Nullable Integer lastTimeCommandUsed;
    /**
     * The unlocked kits of the player.
     */
    private final @NonNull Map<String, Integer> unlocked = new HashMap<>();
}