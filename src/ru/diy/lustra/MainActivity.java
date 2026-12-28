package ru.diy.lustra;
import android.app.Activity; import android.content.Context; import android.content.pm.PackageManager;
import android.graphics.*; import android.hardware.*; import android.os.*; import android.view.*; import android.widget.*; import java.util.*;
public class MainActivity extends Activity implements SensorEventListener {
    private FeronCodes ir; private Vibrator vib; private VfdDisplayView display; private LinearLayout root;
    private SensorManager sensorMgr; private long lastShake = 0; private int themeIdx = 0; private boolean isMaxMode = false;
    private boolean discoOn = false; private int discoStep = 0; private VoiceSpellCaster voice; private Lustra3dButton btnVoice;
    private CountDownTimer sleepTimer; private final Handler handler = new Handler(Looper.getMainLooper());
    private final List<Lustra3dButton> themed = new ArrayList<>(); private final Random rnd = new Random();
    private final String[][] THEMES = {{"НЕОН ЦИАН","#06080D","#00E5FF"},{"ЗОЛОТО 3D","#0C0905","#FFB300"},{"АМЕТИСТ","#0A0610","#D500F9"},{"ИЗУМРУД","#050C09","#00E676"},{"РУБИН","#0D0507","#FF1744"},{"КИБЕРПАНК","#08060F","#FFEA00"}};
    private final Runnable discoTask = new Runnable() { public void run() { if (!discoOn) return; int[] seq = {0xAC, 0xF5, 0xEF, 0xEB}; ir.sendFeron(seq[discoStep++ % 4]); shuffleColors(false); handler.postDelayed(this, 480); } };
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b); ir = new FeronCodes(this); vib = (Vibrator) getSystemService(VIBRATOR_SERVICE);
        sensorMgr = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        voice = new VoiceSpellCaster(this, new VoiceSpellCaster.Callback() {
            public void onState(String st, boolean on) { display.setStatus(st); btnVoice.setLabels("🪄 ПАЛОЧКА ГАРРИ", on ? "СЛУШАЮ ВАС..." : "МАГИЯ ГОЛОСОМ"); btnVoice.setThemeColors(Color.parseColor(on?"#FFD740":"#D500F9"), Color.parseColor(on?"#3D2B05":"#241438"), Color.parseColor(on?"#1F1502":"#130B1F")); }
            public void onCommand(String lbl, int[] cs, String ex) {
                if ("MAX".equals(ex)) isMaxMode = true; else if ("MIN".equals(ex)) isMaxMode = false;
                if ("DISCO".equals(ex)) { toggleDisco(); return; }
                if ("TIMER".equals(ex)) startTimer(30);
                if (cs.length == 1) fire(cs[0], lbl); else if (cs.length > 1) macro(lbl, cs);
            }
        });
        int sbH = 0, rId = getResources().getIdentifier("status_bar_height", "dimen", "android");
        if (rId > 0) sbH = getResources().getDimensionPixelSize(rId);
        root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setPadding(24, sbH + 20, 24, 155);
        display = new VfdDisplayView(this);
        LinearLayout.LayoutParams lpD = new LinearLayout.LayoutParams(-1, 0, 1.15f); lpD.setMargins(0, 0, 0, 10);
        root.addView(display, lpD); display.setOnClickListener(v -> nextTheme());
        root.addView(lbl("ГОЛОС И СЦЕНАРИИ"));
        LinearLayout r1 = row(1f);
        btnVoice = fBtn("🪄 ПАЛОЧКА ГАРРИ", "МАГИЯ ГОЛОСОМ", "#D500F9", "#241438", "#130B1F", v -> { stopDisco(); vib(35); voice.toggle(); });
        r1.addView(btnVoice, cLp());
        r1.addView(tBtn("🚀 ПОЛНЫЙ СВЕТ", "МАКС 100%", v -> { isMaxMode = true; macro("СЦЕНА: ПОЛНЫЙ СВЕТ", new int[]{0xAC,0xAB,0xAB}); }), cLp());
        root.addView(r1);
        LinearLayout r2 = row(1f);
        r2.addView(tBtn("💤 СОН + ТАЙМЕР", "НОЧНИК 30 МИН", v -> { isMaxMode = false; macro("СОН + ТАЙМЕР 30М", new int[]{0xF5,0xA8}); startTimer(30); }), cLp());
        r2.addView(tBtn("🚨 СТРОБОСКОП", "СТАРТ / СТОП", v -> toggleDisco()), cLp());
        root.addView(r2);
        root.addView(lbl("ТОН И РЕЖИМЫ"));
        LinearLayout r3 = row(1.08f);
        r3.addView(fBtn("❄ ХОЛОДНЫЙ +", "6500K + ЯРЧЕ", "#29B6F6", "#10283B", "#091724", v -> fire(0xEF, "ХОЛОДНЫЙ СВЕТ +")), cLp());
        r3.addView(fBtn("🔥 ТЁПЛЫЙ +", "3000K + ЯРЧЕ", "#FFA726", "#38220E", "#211307", v -> fire(0xEB, "ТЁПЛЫЙ СВЕТ +")), cLp());
        root.addView(r3);
        LinearLayout r4 = row(1.05f);
        r4.addView(tBtn("🌙 НОЧНИК / ТОН", "МИН. ЯРКОСТЬ", v -> { isMaxMode = false; fire(0xF5, "НОЧНИК / СМЕНА ТОНА"); }), cLp());
        r4.addView(tBtn("⚡ МАКС / ТОН", "100% ЯРКОСТЬ", v -> { isMaxMode = true; fire(0xAC, "МАКС 100% / СМЕНА ТОНА"); }), cLp());
        root.addView(r4);
        root.addView(lbl("ОСНОВНОЕ УПРАВЛЕНИЕ"));
        LinearLayout r5 = row(1.22f);
        Lustra3dButton bDn = tBtn("🔅 ЯРКОСТЬ −", "ТЕМНЕЕ (ЗАЖАТЬ)", v -> fire(0xBC, "ЯРКОСТЬ −")); bDn.setRepeatAction(() -> fire(0xBC, "ЯРКОСТЬ − (АВТО)")); r5.addView(bDn, cLp());
        Lustra3dButton bUp = tBtn("☀ ЯРКОСТЬ +", "ЯРЧЕ (ЗАЖАТЬ)", v -> fire(0xAB, "ЯРКОСТЬ +")); bUp.setRepeatAction(() -> fire(0xAB, "ЯРКОСТЬ + (АВТО)")); r5.addView(bUp, cLp());
        root.addView(r5);
        LinearLayout r6 = row(1.25f);
        r6.addView(tBtn("⏱ ТАЙМЕР", "30 МИНУТ", v -> { fire(0xA8, "ТАЙМЕР 30 МИН АКТИВЕН"); startTimer(30); }), cLp());
        Lustra3dButton pwr = fBtn("ПИТАНИЕ", "ВКЛ / ВЫКЛ", "#FF5252", "#451216", "#26090B", v -> { if (sleepTimer != null) sleepTimer.cancel(); fire(0xE9, "ПИТАНИЕ ВКЛ / ВЫКЛ"); });
        pwr.setPowerButton(true); r6.addView(pwr, cLp()); root.addView(r6);
        setContentView(root); applyTheme();
    }
    @Override public void onRequestPermissionsResult(int rc, String[] p, int[] g) { if (rc == 101 && g.length > 0 && g[0] == PackageManager.PERMISSION_GRANTED) voice.toggle(); }
    private void toggleDisco() { discoOn = !discoOn; vib(40); if (discoOn) { display.setStatus("🚨 СТРОБОСКОП ВКЛ"); handler.post(discoTask); } else { stopDisco(); display.setStatus("СТРОБОСКОП СТОП"); } }
    private void stopDisco() { discoOn = false; handler.removeCallbacks(discoTask); }
    private void startTimer(int m) { if (sleepTimer != null) sleepTimer.cancel(); sleepTimer = new CountDownTimer(m * 60000L, 1000L) { public void onTick(long ms) { long s = ms / 1000; display.setStatus(String.format("ТАЙМЕР СНА: %02d:%02d", s / 60, s % 60)); } public void onFinish() { display.setStatus("ТАЙМЕР ЗАВЕРШЁН"); } }.start(); }
    private TextView lbl(String s) { TextView tv = new TextView(this); tv.setText(s); tv.setTextColor(Color.parseColor("#607D8B")); tv.setTextSize(11f); tv.setTypeface(Typeface.MONOSPACE, Typeface.BOLD); tv.setGravity(Gravity.CENTER); tv.setPadding(0,10,0,2); return tv; }
    private LinearLayout row(float w) { LinearLayout r = new LinearLayout(this); r.setLayoutParams(new LinearLayout.LayoutParams(-1, 0, w)); return r; }
    private LinearLayout.LayoutParams cLp() { LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -1, 1f); lp.setMargins(2,2,2,2); return lp; }
    private Lustra3dButton tBtn(String t, String s, View.OnClickListener l) { Lustra3dButton b = new Lustra3dButton(this, t, s, Color.CYAN, Color.DKGRAY, Color.BLACK); b.setOnClickListener(l); themed.add(b); return b; }
    private Lustra3dButton fBtn(String t, String s, String a, String tc, String bc, View.OnClickListener l) { Lustra3dButton b = new Lustra3dButton(this, t, s, Color.parseColor(a), Color.parseColor(tc), Color.parseColor(bc)); b.setOnClickListener(l); return b; }
    private void shuffleColors(boolean all) { for (Lustra3dButton b : themed) { if (all || rnd.nextBoolean()) { float h = rnd.nextFloat() * 360f; b.setThemeColors(Color.HSVToColor(new float[]{h, 0.88f, 1f}), Color.HSVToColor(new float[]{h, 0.72f, 0.22f}), Color.HSVToColor(new float[]{h, 0.80f, 0.11f})); } } }
    private void nextTheme() { themeIdx = (themeIdx + 1) % THEMES.length; applyTheme(); vib(25); }
    private void applyTheme() { String[] t = THEMES[themeIdx]; root.setBackgroundColor(Color.parseColor(t[1])); display.setTheme(t[0], Color.parseColor(t[2])); shuffleColors(true); }
    private void vib(int ms) { try { if (vib != null) vib.vibrate(ms); } catch (Throwable ignored) {} }
    private void fire(int c, String s) { stopDisco(); display.setStatus(s); vib(28); ir.sendFeron(c); shuffleColors(false); }
    private void macro(String t, int[] cs) { stopDisco(); display.setStatus(t); vib(45); for (int i = 0; i < cs.length; i++) { final int c = cs[i]; handler.postDelayed(() -> ir.sendFeron(c), i * 350L); } }
    @Override protected void onResume() { super.onResume(); if (sensorMgr != null) { Sensor a = sensorMgr.getDefaultSensor(Sensor.TYPE_ACCELEROMETER); if (a != null) sensorMgr.registerListener(this, a, SensorManager.SENSOR_DELAY_UI); } }
    @Override protected void onPause() { super.onPause(); stopDisco(); if (voice != null) voice.stop(); if (sensorMgr != null) sensorMgr.unregisterListener(this); }
    @Override protected void onDestroy() { super.onDestroy(); if (voice != null) voice.destroy(); }
    @Override public void onSensorChanged(SensorEvent e) { float g = (float) Math.sqrt(e.values[0]*e.values[0]+e.values[1]*e.values[1]+e.values[2]*e.values[2])/SensorManager.GRAVITY_EARTH; if (g > 1.75f && System.currentTimeMillis() - lastShake > 650) { lastShake = System.currentTimeMillis(); if (isMaxMode) fire(0xAC, "ВСТРЯХ: МАКС / ТОН"); else fire(0xF5, "ВСТРЯХ: НОЧНИК / ТОН"); } }
    @Override public void onAccuracyChanged(Sensor s, int a) {}
}
