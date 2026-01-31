package me.isacoff.pearclient.event.impl;

import me.isacoff.pearclient.event.Event;

public class KeyEvent extends Event {
    private final int key;

    public KeyEvent(int key) {
        this.key = key;
    }

    public int getKey() {
        return key;
    }
}
