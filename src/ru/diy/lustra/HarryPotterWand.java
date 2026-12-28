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
        if (!active || e.sensor.getType() != Sensor.TYPE_ACCELEROMETER) return;
        float x = e.values[0], y = e.values[1], z = e.values[2];
        float g = (float) Math.sqrt(x*x + y*y + z*z) / SensorManager.GRAVITY_EARTH;
        long now = System.currentTimeMillis();
        if (g > 2.15f && now - lastCast > 950) {
            lastCast = now;
            if (y > 12f || z > 14f) listener.onSpell("🪄 LUMOS! (СВЕТ)", new int[]{0xAC, 0xEF});
            else if (y < -8f || z < -6f) listener.onSpell("🌑 NOX! (ГАСИМ)", new int[]{0xE9});
            else listener.onSpell("⚡ LUMOS MAXIMA!", new int[]{0xEF, 0xEB, 0xAC});
        }
    }
    @Override public void onAccuracyChanged(Sensor s, int a) {}
}
