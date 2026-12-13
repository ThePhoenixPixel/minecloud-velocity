package de.thephoenixpixel.minecloudvelocity;

import com.google.inject.Inject;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.proxy.ProxyShutdownEvent;
import com.velocitypowered.api.plugin.Plugin;
import com.velocitypowered.api.plugin.PluginContainer;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ProxyServer;
import com.velocitypowered.api.proxy.server.RegisteredServer;

import de.thephoenixpixel.minecloud.Cloud;
import de.thephoenixpixel.minecloud.types.ServiceInfo;
import de.thephoenixpixel.minecloudvelocity.adapter.VelocityAdapter;
import de.thephoenixpixel.minecloudvelocity.adapter.VelocityProxyAdapter;
import de.thephoenixpixel.minecloudvelocity.event.PlayerJoinEvent;
import de.thephoenixpixel.minecloudvelocity.event.PlayerKickedFromServerEvent;
import de.thephoenixpixel.minecloudvelocity.event.PlayerLeaveEvent;
import org.slf4j.Logger;

import java.util.*;

@Plugin(
        id = "minecloud-velocity",
        name = "MineCloud-Velocity",
        version = "1.0"
)
public class MineCloud_Velocity {

    @Inject
    private Logger logger;
    private Cloud cloud;
    private final ProxyServer proxyServer;
    private final PluginContainer pluginContainer;

    @Inject
    public MineCloud_Velocity(ProxyServer proxyServer, Logger logger, PluginContainer pluginContainer) {
        this.logger = logger;
        this.proxyServer = proxyServer;
        this.pluginContainer = pluginContainer;
    }

    @Subscribe
    public void onProxyInitialization(ProxyInitializeEvent event) {
        this.cloud = new Cloud(new VelocityAdapter(this));
        cloud.setProxyAdapter(new VelocityProxyAdapter(this));
        registerEvents();

        if (!cloud.start()) {
            getProxyServer().shutdown();
        }
    }

    @Subscribe
    public void onProxyShutdown(ProxyShutdownEvent event) {
        this.cloud.shutdown("Server Disable");
    }

    private void registerEvents() {
        proxyServer.getEventManager().register(this, new PlayerLeaveEvent(this));
        proxyServer.getEventManager().register(this, new PlayerJoinEvent(this));
        proxyServer.getEventManager().register(this, new PlayerKickedFromServerEvent(this));
    }

    public Cloud getCloud() {
        return this.cloud;
    }

    public ProxyServer getProxyServer() {
        return this.proxyServer;
    }

    public Logger getLogger() {
        return this.logger;
    }

    /*public RegisteredServer getNextDefaultServer(Player player) {
        List<RegisteredServer> allowedServers = new ArrayList<>();

        for (RegisteredServer server : this.getDefaultJoinServer()) {
            String perm = getRegisterServer(server).getGetJoinPermission();

            if (perm == null || perm.isBlank() || player.hasPermission(perm)) {
                allowedServers.add(server);
            }
        }

        if (allowedServers.isEmpty()) {
            this.getLogger().warn("Spieler {} hat keine Permission für Default-Server!", player.getUsername());
            return null;
        }

        // aktuellen Server herausfinden
        RegisteredServer from = player.getCurrentServer()
                .map(ServerConnection::getServer)
                .orElse(null);

        // Wenn nur 1 Server vorhanden ist → prüfen ob es derselbe ist
        if (allowedServers.size() == 1) {
            RegisteredServer only = allowedServers.get(0);
            if (from != null && only.equals(from)) {
                return null; // kein anderer verfügbar
            }
            return only;
        }

        // Zufallsauswahl, aber den 'from'-Server ausschließen
        Random random = new Random();
        RegisteredServer chosen;
        do {
            chosen = allowedServers.get(random.nextInt(allowedServers.size()));
        } while (from != null && chosen.equals(from));

        return chosen;
    }*/

    public Optional<Player> getPlayer(UUID uuid) {
        return this.proxyServer.getPlayer(uuid);
    }

    public Optional<Player> getPlayer(String name) {
        return this.proxyServer.getPlayer(name);
    }

    public Optional<RegisteredServer> getRegisteredServer(String name) {
        return this.proxyServer.getServer(name);
    }

    public Optional<RegisteredServer> getRegisteredServer(ServiceInfo serviceInfo) {
        return this.proxyServer.getServer(serviceInfo.name());
    }

    /*
    private RegisterServerInfo getRegisterServer(RegisteredServer registeredServer) {
        for (RegisterServerInfo server : this.getCloud().getDefaultJoinServer()) {
            if (server.getName().equals(registeredServer.getServerInfo().getName())) {
                return server;
            }
        }
        return null;
    }*/
}
