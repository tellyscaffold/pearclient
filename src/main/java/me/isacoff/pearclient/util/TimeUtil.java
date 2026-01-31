package me.isacoff.pearclient.util;

public class TimeUtil {
    private long time = -1L;

    public boolean passed(long ms) {
        return System.currentTimeMillis() - this.time >= ms;
    }

    public void reset() {
        this.time = System.currentTimeMillis();
    }

    public long getTime() {
        return this.time;
    }

    public void setTime(long time) {
        this.time = time;
    }
}
