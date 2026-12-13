package de.thephoenixpixel.minecloudvelocity.adapter;

import de.thephoenixpixel.minecloud.adapter.Adapter;
import de.thephoenixpixel.minecloudvelocity.MineCloud_Velocity;

public class VelocityAdapter implements Adapter {

    private final MineCloud_Velocity plugin;

    public VelocityAdapter(MineCloud_Velocity plugin) {
        this.plugin = plugin;
    }


    @Override
    public void shutdown(String msg) {
        plugin.getProxyServer().shutdown();
    }

    @Override
    public void logger_info(String msg) {
        plugin.getLogger().info(msg);
    }

    @Override
    public void logger_warning(String msg) {
        plugin.getLogger().warn(msg);
    }

    @Override
    public void logger_error(String msg) {
        plugin.getLogger().error(msg);
    }
}
