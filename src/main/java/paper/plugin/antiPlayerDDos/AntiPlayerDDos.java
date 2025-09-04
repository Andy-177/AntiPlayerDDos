package paper.plugin.antiPlayerDDos;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerLoginEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.net.InetSocketAddress;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public final class AntiPlayerDDos extends JavaPlugin implements Listener {

    // 用于存储IP地址和对应的玩家名称集合
    private final Map<String, Set<String>> ipPlayerMap = new HashMap<>();
    // 限制同一IP下最多允许的玩家数量
    private int maxPlayersPerIP;

    @Override
    public void onEnable() {
        // 注册事件监听器
        getServer().getPluginManager().registerEvents(this, this);

        // 保存默认配置文件
        saveDefaultConfig();

        // 加载配置文件
        maxPlayersPerIP = getConfig().getInt("maxPlayersPerIP", 10); // 默认值为10

        getLogger().info("AntiPlayerDDos plugin has been enabled!");
        getLogger().info("Max players per IP: " + maxPlayersPerIP);
    }

    @Override
    public void onDisable() {
        // 插件关闭逻辑
        getLogger().info("AntiPlayerDDos plugin has been disabled!");
    }

    @EventHandler
    public void onPlayerLogin(PlayerLoginEvent event) {
        // 获取玩家的IP地址
        java.net.InetAddress address = event.getAddress();
        String playerIP = address.getHostAddress(); // 获取IP地址
        // 获取玩家的名称
        String playerName = event.getPlayer().getName();

        // 获取该IP地址下的玩家集合
        Set<String> players = ipPlayerMap.computeIfAbsent(playerIP, k -> new HashSet<>());

        // 检查该IP地址下当前的玩家数量
        if (players.size() >= maxPlayersPerIP) {
            // 设置登录结果为拒绝
            event.setResult(PlayerLoginEvent.Result.KICK_OTHER);
            getLogger().info("Player " + playerName + " (" + playerIP + ") has been kicked due to too many players from the same IP.");
        } else {
            // 否则，允许登录并更新玩家集合
            players.add(playerName);
            getLogger().info("Player " + playerName + " (" + playerIP + ") has logged in. Total players from this IP: " + players.size());
        }
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        // 获取玩家的IP地址
        InetSocketAddress address = (InetSocketAddress) event.getPlayer().getAddress();
        String playerIP = address.getHostString(); // 获取IP地址
        // 获取玩家的名称
        String playerName = event.getPlayer().getName();

        // 从字典中移除玩家的IP地址和玩家名称的映射
        if (ipPlayerMap.containsKey(playerIP)) {
            Set<String> players = ipPlayerMap.get(playerIP);
            players.remove(playerName);
            getLogger().info("Player " + playerName + " (" + playerIP + ") has left. Total players from this IP: " + players.size());

            // 如果同一IP下没有其他玩家，移除该IP地址
            if (players.isEmpty()) {
                ipPlayerMap.remove(playerIP);
                getLogger().info("No more players from IP " + playerIP + ", removing IP from map.");
            }
        }
    }
}