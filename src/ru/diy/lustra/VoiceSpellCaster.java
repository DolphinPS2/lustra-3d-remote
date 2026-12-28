package ru.diy.lustra;
import android.Manifest; import android.app.Activity; import android.content.pm.PackageManager;
import android.media.*; import android.os.*;
public class VoiceSpellCaster {
    public interface Callback { void onState(String status, boolean listening); void onCommand(String label, int[] cmds, String extra); }
    private final Activity act; private final Callback cb; private volatile boolean listening = false; private Thread worker;
    private final Handler h = new Handler(Looper.getMainLooper());
    public VoiceSpellCaster(Activity a, Callback c) { act = a; cb = c; }
    public void toggle() {
        if (Build.VERSION.SDK_INT >= 23 && act.checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            act.requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, 101); return;
        }
        if (listening) { stop(); return; }
        listening = true; cb.onState("🪄", true);
        worker = new Thread(() -> {
            int sr = 16000, minBuf = AudioRecord.getMinBufferSize(sr, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT);
            AudioRecord rec = null;
            try {
                rec = new AudioRecord(MediaRecorder.AudioSource.MIC, sr, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT, Math.max(minBuf, 2048));
                rec.startRecording();
                short[] buf = new short[512];
                int peaks = 0; long lastPeak = 0, speechStart = 0; boolean inSound = false;
                while (listening) {
                    int n = rec.read(buf, 0, buf.length);
                    if (n <= 0) continue;
                    long sum = 0; for (int i = 0; i < n; i++) sum += Math.abs(buf[i]);
                    int amp = (int)(sum / n); long now = System.currentTimeMillis();
                    if (amp > 1400) {
                        if (!inSound) { inSound = true; speechStart = now; peaks++; lastPeak = now; }
                    } else if (amp < 750 && inSound) {
                        inSound = false;
                        if (now - speechStart > 700) { fire("⚡ LUMOS MAXIMA!", new int[]{0xAC, 0xEF}, "MAX"); break; }
                    }
                    if (peaks > 0 && !inSound && now - lastPeak > 500) {
                        if (peaks >= 3) fire("🌑 NOX!", new int[]{0xE9}, "MIN");
                        else if (peaks == 2) fire("⚡ LUMOS MAXIMA!", new int[]{0xAC, 0xEF}, "MAX");
                        else fire("🪄 LUMOS!", new int[]{0xAC}, "MAX");
                        break;
                    }
                }
            } catch (Throwable e) {
                h.post(() -> cb.onState("МИКРОФОН ЗАНЯТ", false));
            } finally {
                listening = false;
                if (rec != null) { try { rec.stop(); rec.release(); } catch (Throwable ignored) {} }
            }
        });
        worker.start();
    }
    private void fire(String lbl, int[] cs, String ex) { listening = false; h.post(() -> { cb.onState(lbl, false); cb.onCommand(lbl, cs, ex); }); }
    public void stop() { listening = false; cb.onState("СИСТЕМА ГОТОВА", false); }
    public void destroy() { listening = false; }
}
