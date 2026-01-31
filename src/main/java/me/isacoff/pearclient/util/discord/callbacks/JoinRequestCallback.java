package me.isacoff.pearclient.util.discord.callbacks;

import com.sun.jna.Callback;
import me.isacoff.pearclient.util.discord.DiscordUser;

public interface JoinRequestCallback extends Callback {
    void apply(final DiscordUser p0);
}