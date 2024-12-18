package it.bitrule.vkits;

import cn.nukkit.Player;
import cn.nukkit.Server;
import cn.nukkit.command.Command;
import cn.nukkit.command.CommandSender;
import cn.nukkit.command.data.CommandParameter;
import cn.nukkit.utils.TextFormat;
import it.bitrule.stray.common.utils.date.DateUtils;
import it.bitrule.stray.server.event.PlayerHasSubscriptionEvent;
import it.bitrule.vkits.factory.PlayerFactory;
import it.bitrule.vkits.player.PlayerInfo;
import lombok.NonNull;

import java.time.Instant;

public class vKitCommand extends Command {

    private final @NonNull PlayerFactory playerFactory;
    private final @NonNull Main plugin;

    public vKitCommand(@NonNull PlayerFactory playerFactory, @NonNull Main plugin) {
        super("vkit", "vKit command", "/vkit <type>");

        this.playerFactory = playerFactory;
        this.plugin = plugin;

        this.commandParameters.clear();
        this.commandParameters.put("default", new CommandParameter[]{
                CommandParameter.newEnum("type", new String[]{"abilities", "keys", "armor"})
        });
    }

    @Override
    public boolean execute(CommandSender sender, String commandLabel, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(TextFormat.RED + "This command can only be used in-game.");

            return true;
        }

        if (args.length == 0) {
            sender.sendMessage(TextFormat.RED + "Usage: /vkit <abilities|keys|armor>");

            return true;
        }

        PlayerHasSubscriptionEvent playerHasSubscriptionEvent = new PlayerHasSubscriptionEvent((Player) sender);
        Server.getInstance().getPluginManager().callEvent(playerHasSubscriptionEvent);

        if (!playerHasSubscriptionEvent.hasSubscription()) {
            sender.sendMessage(TextFormat.RED + "You need a subscription to use this command.");

            return true;
        }

        PlayerInfo playerInfo = this.playerFactory.findById(((Player) sender).getLoginChainData().getXUID());
        if (playerInfo == null) {
            sender.sendMessage(TextFormat.RED + "An error occurred while executing this command.");

            return true;
        }

        int commandCountdown = this.plugin.getConfig().getInt("command-countdown");
        if (commandCountdown == 0) {
            sender.sendMessage(TextFormat.RED + "This command is disabled.");

            return true;
        }

        Integer lastTimeCommandUsed = playerInfo.getLastTimeCommandUsed();
        long timeElapsed = lastTimeCommandUsed != null ? Instant.now().getEpochSecond() - lastTimeCommandUsed : -1L;
        if (timeElapsed > -1L && commandCountdown > timeElapsed) {
            sender.sendMessage(TextFormat.RED + "You need to wait " + DateUtils.parseMillis((commandCountdown - timeElapsed) * 1000L) + " before using this command again.");

            return true;
        }

        String crateName = this.plugin.getConfig().getString("types." + args[0].toLowerCase());
        if (crateName == null || crateName.isBlank()) {
            sender.sendMessage(TextFormat.RED + "Please specify a valid kit type.");

            return true;
        }

        playerInfo.setLastTimeCommandUsed((int) Instant.now().getEpochSecond());

        Server.getInstance()
                .dispatchCommand(
                        Server.getInstance().getConsoleSender(),
                        String.format("cr give \"%s\" \"%s\" 1", crateName, sender.getName())
                );

        sender.sendMessage(TextFormat.GREEN + "You successfully reclaimed the vKit " + TextFormat.DARK_GREEN + args[0] + TextFormat.GREEN + ", you have to wait " + TextFormat.MATERIAL_EMERALD + DateUtils.parseMillis(commandCountdown * 1000L) + TextFormat.GREEN + " to reclaim another one!");

        return true;
    }
}