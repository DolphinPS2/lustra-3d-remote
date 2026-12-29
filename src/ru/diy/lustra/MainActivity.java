package ru.diy.lustra;
import android.animation.ObjectAnimator; import android.app.Activity; import android.content.Context; import android.content.SharedPreferences; import android.content.pm.PackageManager;
import android.graphics.*; import android.hardware.*; import android.os.*; import android.view.*; import android.widget.*; import java.util.*;
public class MainActivity extends Activity implements SensorEventListener {
    private FeronCodes ir; private Vibrator vib; private VfdDisplayView display; private LinearLayout root;
    private FrameLayout outer; private FrameLayout scrollBox; private TextView scrollTv; private ObjectAnimator scrollAnim;
    private SensorManager sensorMgr; private long lastShake = 0; private int themeIdx = 0; private boolean isMaxMode = false, isLightOn = true, leftHand = true;
    private boolean discoOn = false; private int discoStep = 0; private VoiceSpellCaster voice; private Lustra3dButton btnVoice;
    private SharedPreferences prefs; private final List<LinearLayout> rows = new ArrayList<>();
    private CountDownTimer sleepTimer; private final Handler handler = new Handler(Looper.getMainLooper());
    private final List<Lustra3dButton> themed = new ArrayList<>(); private final Random rnd = new Random();
    private final String[][] THEMES = {{"НЕОН ЦИАН","#06080D","#00E5FF"},{"ЗОЛОТО 3D","#0C0905","#FFB300"},{"АМЕТИСТ","#0A0610","#D500F9"},{"ИЗУМРУД","#050C09","#00E676"},{"РУБИН","#0D0507","#FF1744"},{"КИБЕРПАНК","#08060F","#FFEA00"}};
    private final Runnable discoTask = new Runnable() { public void run() { if (!discoOn) return; int[] seq = {0xAC, 0xF5, 0xEF, 0xEB}; ir.sendFeron(seq[discoStep++ % 4]); shuffleColors(false); handler.postDelayed(this, 480); } };
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b); prefs = getSharedPreferences("lustra_prefs", MODE_PRIVATE); leftHand = prefs.getBoolean("left_hand", true);
        ir = new FeronCodes(this); vib = (Vibrator) getSystemService(VIBRATOR_SERVICE); sensorMgr = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        voice = new VoiceSpellCaster(this, new VoiceSpellCaster.Callback() {
            public void onState(String st, boolean on) { if (st != null) display.setStatus(st); btnVoice.setLabels("🪄 ПАЛОЧКА ГАРРИ", on ? "🪄" : "ЗАЖМИ И СКАЖИ"); btnVoice.setThemeColors(Color.parseColor(on?"#FFD740":"#D500F9"), Color.parseColor(on?"#3D2B05":"#241438"), Color.parseColor(on?"#1F1502":"#130B1F")); }
            public void onCommand(String lbl, int cmd, String ex) { if ("MAX".equals(ex)) isMaxMode = true; else if ("MIN".equals(ex)) isMaxMode = false; if ("DISCO".equals(ex)) { toggleDisco(); return; } if ("TIMER".equals(ex)) startTimer(30); if (cmd != 0) fire(cmd, lbl); }
            public void onSecretScroll(String txt) { showGrimoire(txt); }
        });
        int sbH = 0, rId = getResources().getIdentifier("status_bar_height", "dimen", "android"); if (rId > 0) sbH = getResources().getDimensionPixelSize(rId);
        outer = new FrameLayout(this); root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setPadding(24, sbH + 20, 24, 155);
        display = new VfdDisplayView(this); LinearLayout.LayoutParams lpD = new LinearLayout.LayoutParams(-1, 0, 1.15f); lpD.setMargins(0, 0, 0, 10);
        root.addView(display, lpD); display.setOnClickListener(v -> nextTheme());
        display.setLeftHand(leftHand, this::toggleHand);
        root.addView(lbl("ГОЛОС И СЦЕНАРИИ")); LinearLayout r1 = row(1f);
        btnVoice = fBtn("🪄 ПАЛОЧКА ГАРРИ", "ЗАЖМИ И СКАЖИ", "#D500F9", "#241438", "#130B1F", null);
        btnVoice.setHoldCallbacks(() -> { stopDisco(); vib(35); voice.startHold(); }, () -> { voice.stopHold(); hideGrimoire(); });
        addPair(r1, btnVoice, tBtn("🚀 ПОЛНЫЙ СВЕТ", "МАКС 100%", v -> { isMaxMode = true; isLightOn = true; macro("СЦЕНА: ПОЛНЫЙ СВЕТ", new int[]{0xAC,0xAB,0xAB}); })); root.addView(r1);
        LinearLayout r2 = row(1f);
        addPair(r2, tBtn("💤 СОН + ТАЙМЕР", "НОЧНИК 30 МИН", v -> { isMaxMode = false; isLightOn = true; macro("СОН + ТАЙМЕР 30М", new int[]{0xF5,0xA8}); startTimer(30); }), tBtn("🚨 СТРОБОСКОП", "СТАРТ / СТОП", v -> toggleDisco())); root.addView(r2);
        root.addView(lbl("ТОН И РЕЖИМЫ")); LinearLayout r3 = row(1.08f);
        addPair(r3, fBtn("❄ ХОЛОДНЫЙ +", "6500K + ЯРЧЕ", "#29B6F6", "#10283B", "#091724", v -> { isLightOn = true; fire(0xEF, "ХОЛОДНЫЙ СВЕТ +"); }), fBtn("🔥 ТЁПЛЫЙ +", "3000K + ЯРЧЕ", "#FFA726", "#38220E", "#211307", v -> { isLightOn = true; fire(0xEB, "ТЁПЛЫЙ СВЕТ +"); })); root.addView(r3);
        LinearLayout r4 = row(1.05f);
        addPair(r4, tBtn("🌙 НОЧНИК / ТОН", "МИН. ЯРКОСТЬ", v -> { isMaxMode = false; isLightOn = true; fire(0xF5, "НОЧНИК / СМЕНА ТОНА"); }), tBtn("⚡ МАКС / ТОН", "100% ЯРКОСТЬ", v -> { isMaxMode = true; isLightOn = true; fire(0xAC, "МАКС 100% / СМЕНА ТОНА"); })); root.addView(r4);
        root.addView(lbl("ОСНОВНОЕ УПРАВЛЕНИЕ")); LinearLayout r5 = row(1.22f);
        Lustra3dButton bDn = tBtn("🔅 ЯРКОСТЬ −", "ТЕМНЕЕ (ЗАЖАТЬ)", v -> fire(0xBC, "ЯРКОСТЬ −")); bDn.setRepeatAction(() -> fire(0xBC, "ЯРКОСТЬ − (АВТО)"));
        Lustra3dButton bUp = tBtn("☀ ЯРКОСТЬ +", "ЯРЧЕ (ЗАЖАТЬ)", v -> fire(0xAB, "ЯРКОСТЬ +")); bUp.setRepeatAction(() -> fire(0xAB, "ЯРКОСТЬ + (АВТО)"));
        addPair(r5, bDn, bUp); root.addView(r5);
        LinearLayout r6 = row(1.25f);
        Lustra3dButton pwr = fBtn("ПИТАНИЕ", "ВКЛ / ВЫКЛ", "#FF5252", "#451216", "#26090B", v -> { if (sleepTimer != null) sleepTimer.cancel(); isLightOn = !isLightOn; fire(0xE9, "ПИТАНИЕ ВКЛ / ВЫКЛ"); }); pwr.setPowerButton(true);
        addPair(r6, tBtn("⏱ ТАЙМЕР", "30 МИНУТ", v -> { fire(0xA8, "ТАЙМЕР 30 МИН АКТИВЕН"); startTimer(30); }), pwr); root.addView(r6);
        scrollBox = new FrameLayout(this); scrollBox.setVisibility(View.GONE);
        android.graphics.drawable.GradientDrawable gd = new android.graphics.drawable.GradientDrawable(android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM, new int[]{Color.parseColor("#FA0D0906"), Color.parseColor("#FA1B1209"), Color.parseColor("#FA0D0906")});
        gd.setCornerRadius(42f); gd.setStroke(4, Color.parseColor("#FFD740")); scrollBox.setBackground(gd);
        FrameLayout.LayoutParams lpS = new FrameLayout.LayoutParams(-1, -1); lpS.setMargins(28, sbH + 28, 28, 165); scrollBox.setLayoutParams(lpS);
        scrollTv = new TextView(this); scrollTv.setTextColor(Color.parseColor("#FFE082")); scrollTv.setTextSize(20f); scrollTv.setLineSpacing(10f, 1.15f);
        scrollTv.setTypeface(Typeface.SERIF, Typeface.BOLD); scrollTv.setShadowLayer(8f, 0f, 2f, Color.BLACK); scrollTv.setPadding(44, 24, 44, 24);
        scrollBox.addView(scrollTv); outer.addView(root); outer.addView(scrollBox); setContentView(outer); applyTheme();
    }
    private void addPair(LinearLayout r, View left, View right) { rows.add(r); if (leftHand) { r.addView(left, cLp()); r.addView(right, cLp()); } else { r.addView(right, cLp()); r.addView(left, cLp()); } }
    private void toggleHand() { leftHand = !leftHand; prefs.edit().putBoolean("left_hand", leftHand).apply(); display.setLeftHand(leftHand, this::toggleHand); vib(35); for (LinearLayout r : rows) { View v0 = r.getChildAt(0), v1 = r.getChildAt(1); r.removeAllViews(); r.addView(v1, cLp()); r.addView(v0, cLp()); } display.setStatus(leftHand ? "🪄 РЕЖИМ: ЛЕВША" : "🪄 РЕЖИМ: ПРАВША"); }
    private void showGrimoire(String txt) { vib(60); scrollTv.setText(txt); scrollBox.setVisibility(View.VISIBLE); scrollBox.post(() -> { float hBox = scrollBox.getHeight(), hTxt = scrollTv.getHeight(); scrollAnim = ObjectAnimator.ofFloat(scrollTv, "translationY", hBox * 0.85f, -hTxt); scrollAnim.setDuration(16000); scrollAnim.setInterpolator(new android.view.animation.LinearInterpolator()); scrollAnim.setRepeatCount(android.animation.ValueAnimator.INFINITE); scrollAnim.start(); }); }
    private void hideGrimoire() { if (scrollAnim != null) scrollAnim.cancel(); scrollBox.setVisibility(View.GONE); }
    @Override public void onRequestPermissionsResult(int rc, String[] p, int[] g) { if (rc == 101 && g.length > 0 && g[0] == PackageManager.PERMISSION_GRANTED) display.setStatus("🪄 ДОСТУП ДАН! ЗАЖМИ"); }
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
    @Override protected void onPause() { super.onPause(); stopDisco(); hideGrimoire(); if (voice != null) voice.stopHold(); if (sensorMgr != null) sensorMgr.unregisterListener(this); }
    @Override protected void onDestroy() { super.onDestroy(); if (voice != null) voice.destroy(); }
    @Override public void onSensorChanged(SensorEvent e) { float g = (float) Math.sqrt(e.values[0]*e.values[0]+e.values[1]*e.values[1]+e.values[2]*e.values[2])/SensorManager.GRAVITY_EARTH; if (g > 1.75f && System.currentTimeMillis() - lastShake > 650) { lastShake = System.currentTimeMillis(); if (isMaxMode) fire(0xAC, "ВСТРЯХ: МАКС / ТОН"); else fire(0xF5, "ВСТРЯХ: НОЧНИК / ТОН"); } }
    @Override public void onAccuracyChanged(Sensor s, int a) {}
}
