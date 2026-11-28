package cz.ulitka.snowclient;

import cz.ulitka.snowclient.client.ClientHooks;
import cz.ulitka.snowclient.config.Config;
import cz.ulitka.snowclient.module.Modules;
import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** SnowClient 1.0 by UlitkaCZ - client-side only. */
public final class SnowClient implements ClientModInitializer {
    public static final String ID = "snowclient";
    public static final String NAME = "SnowClient";
    public static final String VERSION = "1.0";
    public static final String AUTHOR = "UlitkaCZ";
    public static final Logger LOG = LoggerFactory.getLogger(NAME);

    @Override
    public void onInitializeClient() {
        Modules.init();
        Config.load();
        ClientHooks.init();
        LOG.info("{} {} by {} loaded", NAME, VERSION, AUTHOR);
    }
}
