package it.bitrule.vkits;

import cn.nukkit.plugin.PluginBase;
import it.bitrule.miwiklark.common.Miwiklark;
import it.bitrule.vkits.factory.PlayerFactory;
import it.bitrule.vkits.listener.CrateOpenListener;
import it.bitrule.vkits.listener.KitCanBeReclaimedListener;
import it.bitrule.vkits.listener.PlayerLoginListener;
import it.bitrule.vkits.listener.PlayerQuitListener;
import it.bitrule.vkits.player.PlayerInfo;

public class Main extends PluginBase {

    @Override
    public void onEnable() {
        this.saveDefaultConfig();

        Miwiklark.addRepository(PlayerInfo.class, this.getConfig().getString("mongo-dbname"), "vkits");

        PlayerFactory playerFactory = new PlayerFactory();

        this.getServer().getPluginManager().registerEvents(new PlayerLoginListener(playerFactory), this);
        this.getServer().getPluginManager().registerEvents(new PlayerQuitListener(playerFactory), this);

        this.getServer().getPluginManager().registerEvents(new CrateOpenListener(playerFactory, this), this);
        this.getServer().getPluginManager().registerEvents(new KitCanBeReclaimedListener(playerFactory, this), this);

        this.getServer().getCommandMap().register("vkit", new vKitCommand(playerFactory, this));
    }
}