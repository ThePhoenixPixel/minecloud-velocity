package de.thephoenixpixel.minecloudvelocity.adapter;

import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.server.RegisteredServer;
import com.velocitypowered.api.proxy.server.ServerInfo;

import de.thephoenixpixel.minecloud.adapter.ProxyAdapter;
import de.thephoenixpixel.minecloud.types.CloudPlayer;
import de.thephoenixpixel.minecloud.types.ServiceInfo;
import de.thephoenixpixel.minecloudvelocity.MineCloud_Velocity;

import net.kyori.adventure.text.Component;

import java.util.Optional;

public class VelocityProxyAdapter implements ProxyAdapter {

    private final MineCloud_Velocity plugin;

    public VelocityProxyAdapter(MineCloud_Velocity plugin) {
        this.plugin = plugin;
    }


    @Override
    public void addServer(ServiceInfo server) {
        String name = server.name();

        // remove Server
        removeServer(name);

        // neuen anlegen
        RegisteredServer registeredServer = plugin.getProxyServer().registerServer(new ServerInfo(name, server.address().getInetSocketAddress()));
    }

    @Override
    public void removeServer(String name) {
        // aus proxy löschen
        plugin.getRegisteredServer(name).ifPresent(registeredServer -> {
            plugin.getProxyServer().unregisterServer(registeredServer.getServerInfo());
        });
    }

    @Override
    public void kickAllPlayersFromServer(String name, String message) {
        Optional<RegisteredServer> registeredServer = plugin.getProxyServer().getServer(name);

        if (registeredServer.isPresent()) {
            RegisteredServer server = registeredServer.get();

            for (Player player : server.getPlayersConnected()) {
                player.disconnect(Component.text(message));
            }
        } else {
            this.plugin.getCloud().getCloudLogger().warning("Server " + name + " not found!");
        }
    }

    @Override
    public void sendPlayerToServer(CloudPlayer cloudPlayer, ServiceInfo service) {
        Player player = plugin.getPlayer(cloudPlayer.uuid()).orElse(null);

        if (player == null) {
            this.plugin.getCloud().getCloudLogger().warning("[MineCloud] Player '" + cloudPlayer.name() + "' (" + cloudPlayer.uuid() + ") is not connected to this proxy.");
            return;
        }

        RegisteredServer server = plugin.getProxyServer().getServer(service.name()).orElse(null);

        if (server == null) {
            this.plugin.getCloud().getCloudLogger().warning("[MineCloud] Target server '" + service.name() + "' is not registered on this proxy.");
            return;
        }

        this.plugin.getCloud().getCloudLogger().info("[Cloud] Switching player '" + cloudPlayer.name() + "' to server '" + service.name() + "'");
        player.createConnectionRequest(server).connect().thenAccept(result -> {
            this.plugin.getCloud().getCloudLogger().info("[Cloud] Player '" + cloudPlayer.name() + "' connected to '" + service.name() + "' with result: " + result);

        }).exceptionally(error -> {
            this.plugin.getCloud().getCloudLogger().error("[Cloud] Failed to connect player '" + cloudPlayer.name() + "' to server '" + service.name() + "': " + error.getMessage());

            return null;
        });
    }

}
