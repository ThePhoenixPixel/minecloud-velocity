package de.thephoenixpixel.minecloudvelocity.event;


import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.connection.DisconnectEvent;
import de.thephoenixpixel.minecloud.types.CloudPlayer;
import de.thephoenixpixel.minecloudvelocity.MineCloud_Velocity;

public class PlayerLeaveEvent {

    private final MineCloud_Velocity plugin;

    public PlayerLeaveEvent(MineCloud_Velocity plugin) {
        this.plugin = plugin;
    }

    @Subscribe
    public void onPlayerLeave(DisconnectEvent event) {
        plugin.getCloud().getEvents().onPlayerLeaveServerEvent(new CloudPlayer(event.getPlayer().getUniqueId(), event.getPlayer().getUsername()));
    }

}
