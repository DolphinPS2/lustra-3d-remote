package ru.diy.lustra;
import android.Manifest; import android.app.Activity; import android.content.*; import android.content.pm.*;
import android.os.*; import android.speech.*; import java.io.*; import java.util.*;
public class VoiceSpellCaster implements RecognitionListener {
    public interface Callback { void onState(String status, boolean listening); void onCommand(String label, int cmd, String extra); void onSecretScroll(String text); }
    private final Activity act; private final Callback cb; private SpeechRecognizer sr; private boolean listening = false, handled = false;
    private final List<String> roasts = new ArrayList<>(); private final Random rnd = new Random();
    private final Handler h = new Handler(Looper.getMainLooper());
    public VoiceSpellCaster(Activity a, Callback c) { act = a; cb = c; loadRoasts(); }
    private void loadRoasts() {
        try (BufferedReader br = new BufferedReader(new InputStreamReader(act.getResources().openRawResource(R.raw.hogwarts_roasts), "UTF-8"))) {
            for (String ln; (ln = br.readLine()) != null; ) if (!ln.trim().isEmpty()) roasts.add(ln.trim());
        } catch (Throwable ignored) {}
    }
    public String getGrimoireText() {
        StringBuilder sb = new StringBuilder("📜 СЕКРЕТНЫЙ ГРИМУАР ХОГВАРТСА 📜\n\n");
        try (BufferedReader br = new BufferedReader(new InputStreamReader(act.getResources().openRawResource(R.raw.spells), "UTF-8"))) {
            for (String ln; (ln = br.readLine()) != null; ) { int idx = ln.lastIndexOf("|"); if (idx > 0) sb.append("• ").append(ln.substring(idx + 1)).append("\n\n"); }
        } catch (Throwable ignored) {}
        sb.append("✨ ПАРОЛЬ КАРТЫ: «АЛОХОМОРА» ✨"); return sb.toString();
    }
    public void startHold() {
        if (Build.VERSION.SDK_INT >= 23 && act.checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            act.requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, 101); return;
        }
        if (listening) return;
        try {
            if (sr != null) { try { sr.destroy(); } catch (Throwable ignored) {} sr = null; }
            sr = SpeechRecognizer.createSpeechRecognizer(act); sr.setRecognitionListener(this);
            Intent i = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            i.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ru-RU"); i.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true);
            handled = false; listening = true; cb.onState("🪄 СЛУШАЮ...", true); sr.startListening(i);
        } catch (Throwable e) { cb.onState("🪄 ПАЛОЧКА СПИТ", false); }
    }
    public void stopHold() {
        if (!listening) return; listening = false;
        h.postDelayed(() -> { if (sr != null) { try { sr.stopListening(); } catch (Throwable ignored) {} } if (!handled) cb.onState("🪄 ...", false); }, 250);
    }
    public void destroy() { if (sr != null) { try { sr.destroy(); } catch (Throwable ignored) {} sr = null; } }
    private boolean has(String t, String... keys) { for (String k : keys) if (t.contains(k)) return true; return false; }
    private void parse(ArrayList<String> list, boolean isFinal) {
        if (handled || list == null || list.isEmpty()) return;
        String t = String.join(" ", list).toLowerCase();
        if (has(t, "волан", "волдеморт", "вальдеморт", "voldemort", "нельзя называть")) {
            handled = true; cb.onState("💀 ТАБУ! ТЫ НАЗВАЛ ЕГО ИМЯ!", false);
            h.postDelayed(() -> { try { act.startActivity(new Intent(Intent.ACTION_DELETE, android.net.Uri.parse("package:" + act.getPackageName()))); } catch (Throwable ignored) {} }, 900); return;
        }
        if (has(t, "алохомор", "алохамор", "аллохомор", "alohomora", "шалость", "карта", "тайная")) {
            handled = true; cb.onState("📜 КАРТА МАРОДЁРОВ!", false); cb.onSecretScroll(getGrimoireText()); return;
        }
        if (has(t, "максима", "максимум", "maxima")) { hit("⚡ LUMOS MAXIMA!", 0xEF, "MAX"); return; }
        if (has(t, "солем", "солом", "салем", "solem")) { hit("☀️ LUMOS SOLEM!", 0xEB, "ON"); return; }
        if (has(t, "люмос", "люмус", "лимус", "люмас", "lumos", "limos")) { hit("🪄 LUMOS!", 0xAC, "MAX"); return; }
        if (has(t, "нокс", "накс", "nox")) { hit("🌑 NOX!", 0xE9, "MIN"); return; }
        if (has(t, "обскуро", "абскуро", "обскура", "obscuro")) { hit("🌙 OBSCURO!", 0xF5, "MIN"); return; }
        if (has(t, "экспеллиармус", "экспелиармус", "expelliarmus", "авада", "кедавра", "avada")) { hit("🚨 EXPELLIARMUS!", 0, "DISCO"); return; }
        if (has(t, "темпус", "тэмпус", "tempus")) { hit("⏱ TEMPUS 30M!", 0xA8, "TIMER"); return; }
        if (isFinal && !roasts.isEmpty()) { handled = true; cb.onState(roasts.get(rnd.nextInt(roasts.size())), false); }
    }
    private void hit(String lbl, int cmd, String ex) { handled = true; listening = false; if (sr != null) { try { sr.cancel(); } catch (Throwable ignored) {} } cb.onState(lbl, false); cb.onCommand(lbl, cmd, ex); }
    @Override public void onResults(Bundle b) { if (b != null) parse(b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION), true); }
    @Override public void onPartialResults(Bundle b) { if (b != null) parse(b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION), false); }
    @Override public void onError(int err) { if (!handled && !roasts.isEmpty()) { handled = true; cb.onState(roasts.get(rnd.nextInt(roasts.size())), false); } }
    @Override public void onReadyForSpeech(Bundle p) {} @Override public void onBeginningOfSpeech() {} @Override public void onRmsChanged(float r) {}
    @Override public void onBufferReceived(byte[] b) {} @Override public void onEndOfSpeech() {} @Override public void onEvent(int t, Bundle p) {}
}
