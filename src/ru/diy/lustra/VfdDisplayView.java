package ru.diy.lustra;
import android.content.Context; import android.graphics.*; import android.view.*;
public class VfdDisplayView extends View {
    private String line1 = "ЛЮСТРА АЗКАБАНА • FERON TM70", line2 = "СИСТЕМА ГОТОВА", skinName = "НЕОН ЦИАН";
    private boolean leftHand = true; private Runnable onHandToggle;
    private int accent = Color.parseColor("#00E5FF"); private float pulse = 0f;
    private final Paint pBg = new Paint(Paint.ANTI_ALIAS_FLAG), pGlass = new Paint(Paint.ANTI_ALIAS_FLAG), pBorder = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pTitle = new Paint(Paint.ANTI_ALIAS_FLAG), pMain = new Paint(Paint.ANTI_ALIAS_FLAG), pSkin = new Paint(Paint.ANTI_ALIAS_FLAG), pDot = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    public VfdDisplayView(Context ctx) {
        super(ctx); setClickable(true); pBorder.setStyle(Paint.Style.STROKE);
        pTitle.setTypeface(Typeface.MONOSPACE); pTitle.setTextSize(28f);
        pMain.setColor(Color.WHITE); pMain.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD)); pMain.setTextAlign(Paint.Align.CENTER); pMain.setShadowLayer(20f, 0f, 0f, Color.argb(190, 0, 229, 255));
        pSkin.setTypeface(Typeface.MONOSPACE); pSkin.setTextSize(26f); pSkin.setTextAlign(Paint.Align.RIGHT);
    }
    public void setStatus(String s) { line2 = s; pulse = 1f; invalidate(); }
    public void setTheme(String sk, int acc) { skinName = sk; accent = acc; invalidate(); }
    public void setLeftHand(boolean lh, Runnable toggle) { leftHand = lh; onHandToggle = toggle; invalidate(); }
    @Override public boolean onTouchEvent(MotionEvent e) {
        if (e.getAction() == MotionEvent.ACTION_UP && e.getX() > getWidth() * 0.58f && e.getY() < getHeight() * 0.45f && onHandToggle != null) { onHandToggle.run(); return true; }
        return super.onTouchEvent(e);
    }
    @Override protected void onDraw(Canvas c) {
        float w = getWidth(), h = getHeight(); rect.set(10f, 10f, w - 10f, h - 10f);
        pBg.setShader(new LinearGradient(0, 0, 0, h, Color.parseColor("#131722"), Color.parseColor("#0A0D14"), Shader.TileMode.CLAMP)); c.drawRoundRect(rect, 34f, 34f, pBg);
        long now = android.os.SystemClock.uptimeMillis();
        float gx = -400f + ((now % 5500L) / 5500f) * (w + 900f);
        pGlass.setShader(new LinearGradient(gx, 0, gx + 320f, h, new int[]{0, Color.argb(6,255,255,255), Color.argb(16,255,255,255), Color.argb(6,255,255,255), 0}, new float[]{0f, 0.35f, 0.5f, 0.65f, 1f}, Shader.TileMode.CLAMP)); c.drawRoundRect(rect, 34f, 34f, pGlass);
        float span = w * 2.2f, flow = ((now % 14000L) / 14000f) * span;
        int[] cols = {Color.parseColor("#40C4FF"), Color.parseColor("#B388FF"), Color.parseColor("#FF80AB"), Color.parseColor("#FFD740"), Color.parseColor("#69F0AE"), Color.parseColor("#40C4FF")};
        pBorder.setShader(new LinearGradient(flow, 0, flow + span, h, cols, null, Shader.TileMode.REPEAT));
        pBorder.setAlpha(65); pBorder.setStrokeWidth(7f); c.drawRoundRect(rect, 34f, 34f, pBorder);
        pBorder.setAlpha(210); pBorder.setStrokeWidth(2.5f); c.drawRoundRect(rect, 34f, 34f, pBorder); pBorder.setShader(null);
        if (pulse > 0.02f) pulse *= 0.88f; float botY = h * 0.85f;
        pDot.setColor(accent); pDot.setAlpha((int)(80 + 175 * pulse)); c.drawCircle(42f, botY - 8f, 8f + 4f * pulse, pDot);
        pTitle.setColor(accent); c.drawText(line1, 64f, botY, pTitle);
        pSkin.setColor(accent); pSkin.setAlpha(215); c.drawText(leftHand ? "🪄 ЛЕВША ⇄" : "🪄 ПРАВША ⇄", w - 34f, h * 0.24f, pSkin);
        pSkin.setAlpha(185); c.drawText("◈ " + skinName, w - 34f, botY, pSkin);
        float sz = 72f; pMain.setTextSize(sz); while (pMain.measureText(line2) > w - 70f && sz > 34f) { sz -= 2f; pMain.setTextSize(sz); }
        pMain.setShader(new LinearGradient(flow, 0, flow + span, 0, cols, null, Shader.TileMode.REPEAT)); c.drawText(line2, w / 2f, h * 0.56f, pMain);
        postInvalidateOnAnimation();
    }
}
