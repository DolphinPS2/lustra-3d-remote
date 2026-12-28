package ru.diy.lustra;
import android.app.Activity; import android.content.Context; import android.graphics.*; import android.hardware.*;
import android.os.*; import android.view.*; import android.widget.*; import java.util.*;
public class MainActivity extends Activity implements SensorEventListener {
    private FeronCodes ir; private Vibrator vib; private VfdDisplayView display; private LinearLayout root;
    private SensorManager sensorMgr; private long lastShake = 0; private int themeIdx = 0; private boolean isMaxMode = false; private CountDownTimer sleepTimer;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final List<Lustra3dButton> themed = new ArrayList<>(); private final Random rnd = new Random(); private final String[][] NEON = {{"#00E5FF","#162033","#0D1320"},{"#FFB300","#291E10","#171108"},{"#D500F9","#241438","#130B1F"},{"#00E676","#11291E","#0A1711"},{"#FF1744","#2E1118","#1A090D"},{"#FFEA00","#1E1836","#110D21"},{"#2979FF","#111E38","#091121"},{"#FF4081","#2E1122","#1A0913"}};
    private final String[][] THEMES = {
        {"НЕОН ЦИАН","#06080D","#00E5FF","#162033","#0D1320"},{"ЗОЛОТО 3D","#0C0905","#FFB300","#291E10","#171108"},
        {"АМЕТИСТ","#0A0610","#D500F9","#241438","#130B1F"},{"ИЗУМРУД","#050C09","#00E676","#11291E","#0A1711"},
        {"РУБИН","#0D0507","#FF1744","#2E1118","#1A090D"},{"КИБЕРПАНК","#08060F","#FFEA00","#1E1836","#110D21"}};
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b); ir = new FeronCodes(this); vib = (Vibrator) getSystemService(VIBRATOR_SERVICE);
        sensorMgr = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        int sbH = 0, rId = getResources().getIdentifier("status_bar_height", "dimen", "android");
        if (rId > 0) sbH = getResources().getDimensionPixelSize(rId);
        root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setPadding(24, sbH + 20, 24, 155);
        display = new VfdDisplayView(this);
        LinearLayout.LayoutParams lpD = new LinearLayout.LayoutParams(-1, 0, 1.15f); lpD.setMargins(0, 0, 0, 10);
        root.addView(display, lpD); display.setOnClickListener(v -> nextTheme());
        root.addView(lbl("СЦЕНАРИИ ОСВЕЩЕНИЯ"));
        LinearLayout r1 = row(1f);
        r1.addView(tBtn("🎬 КИНОТЕАТР", "ТЁПЛЫЙ ВЕЧЕР", v -> macro("СЦЕНА: КИНОТЕАТР", new int[]{0xBC,0xBC,0xBC,0xBC})), cLp());
        r1.addView(tBtn("🚀 ПОЛНЫЙ СВЕТ", "МАКС 100%", v -> { isMaxMode = true; macro("СЦЕНА: ПОЛНЫЙ СВЕТ", new int[]{FeronCodes.CMD_MODE_AC, FeronCodes.CMD_BRIGHT_UP, FeronCodes.CMD_BRIGHT_UP}); }), cLp());
        root.addView(r1);
        LinearLayout r2 = row(1f);
        r2.addView(tBtn("💤 СОН + ТАЙМЕР", "НОЧНИК 30 МИН", v -> { isMaxMode = false; macro("СОН + ТАЙМЕР 30М", new int[]{FeronCodes.CMD_WARM_F5, FeronCodes.CMD_TIMER_A8}); startTimer(30); }), cLp());
        r2.addView(tBtn("🌊 ВОЛНА СВЕТА", "РЕЛАКС-ЦИКЛ", v -> macro("СЦЕНА: ВОЛНА СВЕТА", new int[]{FeronCodes.CMD_WARM_F5, FeronCodes.CMD_NIGHT_EB, FeronCodes.CMD_COLD, FeronCodes.CMD_WARM_F5})), cLp());
        root.addView(r2);
        root.addView(lbl("ТОН И РЕЖИМЫ"));
        LinearLayout r3 = row(1.08f);
        r3.addView(fBtn("❄ ХОЛОДНЫЙ +", "6500K + ЯРЧЕ", "#29B6F6", "#10283B", "#091724", v -> fire(FeronCodes.CMD_COLD, "ХОЛОДНЫЙ СВЕТ +")), cLp());
        r3.addView(fBtn("🔥 ТЁПЛЫЙ +", "3000K + ЯРЧЕ", "#FFA726", "#38220E", "#211307", v -> fire(FeronCodes.CMD_NIGHT_EB, "ТЁПЛЫЙ СВЕТ +")), cLp());
        root.addView(r3);
        LinearLayout r4 = row(1.05f);
        r4.addView(tBtn("🌙 НОЧНИК / ТОН", "МИН. ЯРКОСТЬ", v -> { isMaxMode = false; if (isMaxMode) fire(FeronCodes.CMD_MODE_AC, "ВСТРЯХ: МАКС / ТОН"); else fire(FeronCodes.CMD_WARM_F5, "ВСТРЯХ: НОЧНИК / ТОН"); }), cLp());
        r4.addView(tBtn("⚡ МАКС / ТОН", "100% ЯРКОСТЬ", v -> { isMaxMode = true; fire(FeronCodes.CMD_MODE_AC, "МАКС 100% / СМЕНА ТОНА"); }), cLp());
        root.addView(r4);
        root.addView(lbl("ОСНОВНОЕ УПРАВЛЕНИЕ"));
        LinearLayout r5 = row(1.22f);
        Lustra3dButton bDn = tBtn("🔅 ЯРКОСТЬ −", "ТЕМНЕЕ (ЗАЖАТЬ)", v -> fire(FeronCodes.CMD_BRIGHT_DN, "ЯРКОСТЬ −")); bDn.setRepeatAction(() -> fire(FeronCodes.CMD_BRIGHT_DN, "ЯРКОСТЬ − (АВТО)")); r5.addView(bDn, cLp());
        Lustra3dButton bUp = tBtn("☀ ЯРКОСТЬ +", "ЯРЧЕ (ЗАЖАТЬ)", v -> fire(FeronCodes.CMD_BRIGHT_UP, "ЯРКОСТЬ +")); bUp.setRepeatAction(() -> fire(FeronCodes.CMD_BRIGHT_UP, "ЯРКОСТЬ + (АВТО)")); r5.addView(bUp, cLp());
        root.addView(r5);
        LinearLayout r6 = row(1.25f);
        r6.addView(tBtn("⏱ ТАЙМЕР", "30 МИНУТ", v -> { fire(FeronCodes.CMD_TIMER_A8, "ТАЙМЕР 30 МИН АКТИВЕН"); startTimer(30); }), cLp());
        Lustra3dButton pwr = fBtn("ПИТАНИЕ", "ВКЛ / ВЫКЛ", "#FF5252", "#451216", "#26090B", v -> { if (sleepTimer != null) sleepTimer.cancel(); fire(FeronCodes.CMD_POWER, "ПИТАНИЕ ВКЛ / ВЫКЛ"); });
        pwr.setPowerButton(true); r6.addView(pwr, cLp()); root.addView(r6);
        setContentView(root); applyTheme();
    }
    private void startTimer(int m) {
        if (sleepTimer != null) sleepTimer.cancel();
        sleepTimer = new CountDownTimer(m * 60000L, 1000L) {
            public void onTick(long ms) { long s = ms / 1000; display.setStatus(String.format("ТАЙМЕР СНА: %02d:%02d", s / 60, s % 60)); }
            public void onFinish() { display.setStatus("ТАЙМЕР ЗАВЕРШЁН"); }
        }.start();
    }
    private TextView lbl(String s) { TextView tv = new TextView(this); tv.setText(s); tv.setTextColor(Color.parseColor("#607D8B")); tv.setTextSize(11f); tv.setTypeface(Typeface.MONOSPACE, Typeface.BOLD); tv.setGravity(Gravity.CENTER); tv.setPadding(0,10,0,2); return tv; }
    private LinearLayout row(float w) { LinearLayout r = new LinearLayout(this); r.setLayoutParams(new LinearLayout.LayoutParams(-1, 0, w)); return r; }
    private LinearLayout.LayoutParams cLp() { LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -1, 1f); lp.setMargins(2,2,2,2); return lp; }
    private Lustra3dButton tBtn(String t, String s, View.OnClickListener l) { Lustra3dButton b = new Lustra3dButton(this, t, s, Color.CYAN, Color.DKGRAY, Color.BLACK); b.setOnClickListener(l); themed.add(b); return b; }
    private Lustra3dButton fBtn(String t, String s, String a, String tc, String bc, View.OnClickListener l) { Lustra3dButton b = new Lustra3dButton(this, t, s, Color.parseColor(a), Color.parseColor(tc), Color.parseColor(bc)); b.setOnClickListener(l); return b; }
    private void shuffleColors(boolean all) { for (Lustra3dButton b : themed) { if (all || rnd.nextBoolean()) { float h = rnd.nextFloat() * 360f; b.setThemeColors(Color.HSVToColor(new float[]{h, 0.88f, 1f}), Color.HSVToColor(new float[]{h, 0.72f, 0.22f}), Color.HSVToColor(new float[]{h, 0.80f, 0.11f})); } } }
    private void nextTheme() { themeIdx = (themeIdx + 1) % THEMES.length; applyTheme(); vib(25); }
    private void applyTheme() { String[] t = THEMES[themeIdx]; root.setBackgroundColor(Color.parseColor(t[1])); display.setTheme(t[0], Color.parseColor(t[2])); shuffleColors(true); }
    private void vib(int ms) { try { if (vib != null) vib.vibrate(ms); } catch (Throwable ignored) {} }
    private void fire(int c, String s) { display.setStatus(s); vib(28); ir.sendFeron(c); shuffleColors(false); }
    private void macro(String t, int[] cs) { display.setStatus(t); vib(45); for (int i = 0; i < cs.length; i++) { final int c = cs[i]; handler.postDelayed(() -> ir.sendFeron(c), i * 420L); } }
    @Override protected void onResume() { super.onResume(); if (sensorMgr != null) { Sensor a = sensorMgr.getDefaultSensor(Sensor.TYPE_ACCELEROMETER); if (a != null) sensorMgr.registerListener(this, a, SensorManager.SENSOR_DELAY_UI); } }
    @Override protected void onPause() { super.onPause(); if (sensorMgr != null) sensorMgr.unregisterListener(this); }
    @Override public void onSensorChanged(SensorEvent e) { float g = (float) Math.sqrt(e.values[0]*e.values[0]+e.values[1]*e.values[1]+e.values[2]*e.values[2])/SensorManager.GRAVITY_EARTH; if (g > 2.35f && System.currentTimeMillis() - lastShake > 700) { lastShake = System.currentTimeMillis(); nextTheme(); } }
    @Override public void onAccuracyChanged(Sensor s, int a) {}
}
