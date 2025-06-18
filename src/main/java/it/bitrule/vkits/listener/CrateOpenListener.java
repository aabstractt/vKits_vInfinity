package it.bitrule.vkits.listener;

import cn.nukkit.Player;
import cn.nukkit.Server;
import cn.nukkit.block.BlockEmeraldBlock;
import cn.nukkit.block.BlockHopper;
import cn.nukkit.block.BlockIronBlock;
import cn.nukkit.event.EventHandler;
import cn.nukkit.event.Listener;
import cn.nukkit.inventory.fake.FakeInventory;
import cn.nukkit.inventory.fake.FakeInventoryType;
import cn.nukkit.item.Item;
import cn.nukkit.scheduler.TaskHandler;
import cn.nukkit.utils.TextFormat;
import it.bitrule.plorex.crates.event.CrateOpenEvent;
import it.bitrule.plorex.crates.object.rewards.CrateReward;
import it.bitrule.stray.common.utils.date.DateUtils;
import it.bitrule.vkits.Main;
import it.bitrule.vkits.factory.PlayerFactory;
import it.bitrule.vkits.player.PlayerInfo;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Stream;

@RequiredArgsConstructor
public class CrateOpenListener implements Listener {

    private final @NonNull PlayerFactory playerFactory;
    private final @NonNull Main plugin;

    @EventHandler
    public void onCrateOpenEvent(@NonNull CrateOpenEvent ev) {
        Player player = ev.getPlayer();
        if (!player.isOnline()) {
            throw new IllegalStateException("Player is not online!");
        }

        PlayerInfo playerInfo = this.playerFactory.findById(player.getLoginChainData().getXUID());
        if (playerInfo == null) {
            throw new IllegalStateException("PlayerInfo is null!");
        }

        if (!this.plugin.getConfig().getStringList("crates").contains(ev.getCrate().getName())) return;

        ev.setCancelled();

        player.getInventory().setItemInHand(player.getInventory().getItemInHand().decrement(1));

        player.sendMessage(TextFormat.colorize("&b&lInfinity &8» &r&7You have 10% chance to unlock the &l" + ev.getCrate().getDisplayName() + "&r&7 vKit!"));

        FakeInventory fakeInventory = new FakeInventory(FakeInventoryType.CHEST);
        fakeInventory.setTitle(TextFormat.colorize("&r&8Unlock &l" + ev.getCrate().getDisplayName() + "&r&8 vKit?"));
        fakeInventory.setDefaultItemHandler((fakeInventory1, i, item, item1, itemStackRequestActionEvent) -> itemStackRequestActionEvent.setCancelled());

        fakeInventory.setItem(4, new BlockHopper().toItem()
                .setCustomName(TextFormat.colorize("&r&l&610%&r&7 chance to unlock the &l" + ev.getCrate().getDisplayName() + "&r&7 vKit!"))
        );
        for (int slot = 9; slot < 18; slot++) {
            fakeInventory.setItem(slot, (slot == 9 ? new BlockEmeraldBlock() : new BlockIronBlock()).toItem());
        }

        player.addWindow(fakeInventory);

        AtomicInteger currentSlot = new AtomicInteger(9);
        AtomicInteger currentTick = new AtomicInteger(0);

        AtomicInteger expectedTick = new AtomicInteger(Stream.of(ev.getRewards()).anyMatch(crateReward -> crateReward.getWeight() == 10.0)
                ? 15
                : ThreadLocalRandom.current().nextDouble(1.0) < 0.5 ? 14 : 16
        );

        Runnable updateSlot = () -> {
            int oldSlot = currentSlot.get();
            if (currentSlot.incrementAndGet() == 18) {
                currentSlot.set(9);
            }

            Item oldItem = fakeInventory.getItem(currentSlot.get());

            fakeInventory.setItem(currentSlot.get(), fakeInventory.getItem(oldSlot));
            fakeInventory.setItem(oldSlot, oldItem);
        };

        AtomicReference<TaskHandler> taskHandler = new AtomicReference<>(null);
        taskHandler.set(Server.getInstance()
                .getScheduler()
                .scheduleDelayedRepeatingTask(
                        this.plugin,
                        () -> {
                            // Cancel the task and submit the rewards if the animation is over or the player closes the inventory
                            if (currentTick.get() == expectedTick.get() || fakeInventory.getViewers().isEmpty()) {
                                Optional.ofNullable(taskHandler.get())
                                        .ifPresentOrElse(
                                                TaskHandler::cancel,
                                                () -> {
                                                    throw new IllegalStateException("TaskHandler is null!");
                                                });

                                if (expectedTick.get() == 15) {
                                    long expireAt = System.currentTimeMillis() + TimeUnit.DAYS.toMillis(30L);
                                    playerInfo.getUnlocked().put(
                                            ev.getCrate().getName().toLowerCase(),
                                            (int) (expireAt / 1000L)
                                    );

                                    player.sendMessage(TextFormat.colorize("&b&lInfinity &8» &r&7You have unlocked the &l" + ev.getCrate().getDisplayName() + "&r&7 vKit for 1 month!"));
                                } else {
                                    player.sendMessage(TextFormat.colorize("&b&lInfinity &8» &r&7You did not unlock the &l" + ev.getCrate().getDisplayName() + "&r&7 vKit!"));
                                }

                                fakeInventory.close(player);

                                for (CrateReward crateReward : ev.getRewards()) {
                                    crateReward.submit(player);
                                }

                                return;
                            }

                            updateSlot.run();
                            currentTick.incrementAndGet();
                        },
                        7,
                        7
                ));
    }
}
