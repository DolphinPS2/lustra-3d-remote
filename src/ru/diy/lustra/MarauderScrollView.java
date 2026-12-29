package ru.diy.lustra;
import android.content.Context; import android.graphics.*; import android.text.*; import android.view.View;
public class MarauderScrollView extends View {
    private StaticLayout layout; private float scrollY = 0f; private long startMs = 0;
    private final Paint pBg = new Paint(Paint.ANTI_ALIAS_FLAG), pBorder = new Paint(Paint.ANTI_ALIAS_FLAG), pWarn = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final TextPaint pText = new TextPaint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    public MarauderScrollView(Context ctx) {
        super(ctx); pBorder.setStyle(Paint.Style.STROKE);
        pText.setColor(Color.WHITE); pText.setTextSize(46f); pText.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        pWarn.setColor(Color.parseColor("#FF5252")); pWarn.setTextSize(32f); pWarn.setTypeface(Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)); pWarn.setTextAlign(Paint.Align.CENTER);
    }
    public void showText(String txt) {
        int w = Math.max(400, getWidth() - 110);
        layout = new StaticLayout(txt, pText, w, Layout.Alignment.ALIGN_NORMAL, 1.25f, 12f, false);
        startMs = android.os.SystemClock.uptimeMillis(); setVisibility(VISIBLE); invalidate();
    }
    @Override protected void onDraw(Canvas c) {
        if (getVisibility() != VISIBLE || layout == null) return;
        float w = getWidth(), h = getHeight(); rect.set(16f, 16f, w - 16f, h - 16f);
        pBg.setShader(new LinearGradient(0, 0, w, h, new int[]{Color.parseColor("#FA0C0914"), Color.parseColor("#FA160E24"), Color.parseColor("#FA0A0D16")}, null, Shader.TileMode.CLAMP));
        c.drawRoundRect(rect, 42f, 42f, pBg);
        long now = android.os.SystemClock.uptimeMillis();
        float span = w * 2.2f, flow = ((now % 10000L) / 10000f) * span;
        int[] cols = {Color.parseColor("#40C4FF"), Color.parseColor("#D500F9"), Color.parseColor("#FF80AB"), Color.parseColor("#FFD740"), Color.parseColor("#69F0AE"), Color.parseColor("#40C4FF")};
        pBorder.setShader(new LinearGradient(flow, 0, flow + span, h, cols, null, Shader.TileMode.REPEAT));
        pBorder.setAlpha(80); pBorder.setStrokeWidth(9f); c.drawRoundRect(rect, 42f, 42f, pBorder);
        pBorder.setAlpha(235); pBorder.setStrokeWidth(3f); c.drawRoundRect(rect, 42f, 42f, pBorder);
        c.save(); c.clipRect(24f, 36f, w - 24f, h - 105f);
        float total = h * 0.75f + layout.getHeight();
        float elapsed = ((now - startMs) % 18000L) / 18000f;
        scrollY = h * 0.75f - elapsed * total;
        pText.setShader(new LinearGradient(flow, 0, flow + span, h * 0.6f, cols, null, Shader.TileMode.REPEAT));
        c.translate(55f, scrollY); layout.draw(c); c.restore();
        pWarn.setAlpha((int)(155 + 100 * Math.sin(now / 260.0)));
        c.drawText("💀 ТАБУ: НЕ НАЗЫВАЙ ТОГО, КОГО НЕЛЬЗЯ!", w / 2f, h - 46f, pWarn);
        postInvalidateOnAnimation();
    }
}
