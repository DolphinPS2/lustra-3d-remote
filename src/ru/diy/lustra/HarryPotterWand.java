package ru.diy.lustra;
import android.hardware.*;
public class HarryPotterWand implements SensorEventListener {
    public interface SpellListener { void onSpell(String name, int[] cmds); }
    private final SpellListener listener;
    private boolean active = false;
    private long lastCast = 0;
    public HarryPotterWand(SpellListener l) { listener = l; }
    public void setActive(boolean a) { active = a; }
    public boolean isActive() { return active; }
    @Override public void onSensorChanged(SensorEvent e) {
        if (!active) return;
        long now = System.currentTimeMillis();
        if (now - lastCast < 550) return;
        if (e.sensor.getType() == Sensor.TYPE_GYROSCOPE) {
            float wx = e.values[0], wy = e.values[1], wz = e.values[2];
            if (wx > 2.1f) { lastCast = now; listener.onSpell("🪄 LUMOS! (СВЕТ)", new int[]{0xAC, 0xEF}); }
            else if (wx < -2.1f) { lastCast = now; listener.onSpell("🌑 NOX! (ГАСИМ)", new int[]{0xE9}); }
            else if (Math.abs(wy) > 2.3f || Math.abs(wz) > 2.3f) { lastCast = now; listener.onSpell("⚡ LUMOS MAXIMA!", new int[]{0xEF, 0xEB, 0xAC}); }
        }
    }
    @Override public void onAccuracyChanged(Sensor s, int a) {}
}
