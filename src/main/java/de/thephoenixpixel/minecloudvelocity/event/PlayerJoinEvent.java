package de.thephoenixpixel.minecloudvelocity.event;

import com.velocitypowered.api.event.Continuation;
import com.velocitypowered.api.event.PostOrder;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.player.PlayerChooseInitialServerEvent;

import com.velocitypowered.api.proxy.server.RegisteredServer;
import de.thephoenixpixel.minecloud.types.CloudPlayer;
import de.thephoenixpixel.minecloudvelocity.MineCloud_Velocity;
import net.kyori.adventure.text.Component;

import java.util.Optional;

public class PlayerJoinEvent {

    private final MineCloud_Velocity plugin;

    public PlayerJoinEvent(MineCloud_Velocity plugin) {
        this.plugin = plugin;
    }

    @Subscribe(order = PostOrder.FIRST)
    public void onPlayerChooseInitialServer(PlayerChooseInitialServerEvent event, Continuation continuation) {

        CloudPlayer player = new CloudPlayer(event.getPlayer().getUniqueId(), event.getPlayer().getUsername());

        plugin.getCloud().getRequests().findServerForPlayer(player).whenComplete((service, throwable) -> {
            try {
                if (throwable != null || service == null) {
                    plugin.getLogger().warn("No server found.");
                    event.getPlayer().disconnect(Component.text("No server available. =("));
                    return;
                }

                Optional<RegisteredServer> server = plugin.getRegisteredServer(service);

                if (server.isEmpty()) {
                    plugin.getLogger().warn("Server: '" + service.name() + "' not registered.");
                    event.getPlayer().disconnect(Component.text("Target server unavailable."));
                    plugin.getLogger().info("Available Servers are: " + plugin.getProxyServer().getAllServers().toString());
                    return;
                }

                event.setInitialServer(server.get());

                plugin.getCloud().getEvents().onPlayerJoinServerEvent(player);

            } finally {
                continuation.resume();
            }

        });

    }
}




