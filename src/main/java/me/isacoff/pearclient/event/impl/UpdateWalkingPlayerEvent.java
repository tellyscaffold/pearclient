package me.isacoff.pearclient.event.impl;

import me.isacoff.pearclient.event.Event;
import me.isacoff.pearclient.event.Stage;

public class UpdateWalkingPlayerEvent extends Event {
    private final Stage stage;

    public UpdateWalkingPlayerEvent(Stage stage) {
        this.stage = stage;
    }

    public Stage getStage() {
        return stage;
    }
}
