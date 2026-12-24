package com.ursine;

import net.minecraft.client.gui.screen.multiplayer.ConnectScreen;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.client.option.ServerList;

public class UrsineServers extends UrsineMenu {
    private static final String COMPLEX = "hub.mc-complex.com";

    @Override
    protected String heading() { return "SERVERS"; }

    @Override
    protected void init() {
        int w = 200, x = width / 2 - w / 2, y = height / 4 + 22;
        addDrawableChild(new UrsineButton(x, y, w, "\u2605 ComplexGaming",
                () -> join(new ServerInfo("ComplexGaming", COMPLEX, ServerInfo.ServerType.OTHER))));

        ServerList list = new ServerList(client);
        list.loadFile();
        int shown = 0;
        for (int i = 0; i < list.size() && shown < 4; i++) {
            ServerInfo server = list.get(i);
            if (server.address.equalsIgnoreCase(COMPLEX)) continue;
            shown++;
            addDrawableChild(new UrsineButton(x, y + shown * 24, w, server.name, () -> join(server)));
        }

        int bottom = y + (shown + 1) * 24 + 6;
        addDrawableChild(new UrsineButton(x, bottom, 98, "Back", this::close));
        addDrawableChild(new UrsineButton(x + 102, bottom, 98, "Add / Edit",
                () -> client.setScreen(new VanillaServers(this))));
    }

    private void join(ServerInfo server) {
        ConnectScreen.connect(this, client, ServerAddress.parse(server.address), server, false, null);
    }

    @Override
    public boolean shouldCloseOnEsc() { return true; }

    @Override
    public void close() { client.setScreen(new UrsineMenu()); }
}
