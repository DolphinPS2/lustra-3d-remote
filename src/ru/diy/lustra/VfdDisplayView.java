package ru.diy.lustra;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.view.View;

public class VfdDisplayView extends View {
    private String line1 = "ЛЮСТРА 3D • FERON TM70";
    private String line2 = "СИСТЕМА ГОТОВА";
    private String skinName = "НЕОН ЦИАН";
    private int accent = Color.parseColor("#00E5FF");
    private float shimmerX = -200f;
    private float pulse = 0f;

    private final Paint pBg = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pGlass = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pBorder = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pTitle = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pMain = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pSkin = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pDot = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();

    public VfdDisplayView(Context ctx) {
        super(ctx);
        setClickable(true);
        pBorder.setStyle(Paint.Style.STROKE);
        pBorder.setStrokeWidth(3f);

        pTitle.setTypeface(Typeface.MONOSPACE);
        pTitle.setTextSize(28f);

        pMain.setColor(Color.WHITE);
        pMain.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        pMain.setTextSize(68f); pMain.setTextAlign(Paint.Align.CENTER); pMain.setShadowLayer(20f, 0f, 0f, Color.argb(190, 0, 229, 255));

        pSkin.setTypeface(Typeface.MONOSPACE);
        pSkin.setTextSize(26f);
        pSkin.setTextAlign(Paint.Align.RIGHT);
    }

    public void setStatus(String actionText) {
        this.line2 = actionText;
        this.pulse = 1f;
        invalidate();
    }

    public void setTheme(String skin, int accentColor) {
        this.skinName = skin;
        this.accent = accentColor;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas c) {
        float w = getWidth();
        float h = getHeight();
        rect.set(10f, 10f, w - 10f, h - 10f);

        pBg.setShader(new LinearGradient(0, 0, 0, h,
                Color.parseColor("#131722"), Color.parseColor("#0A0D14"), Shader.TileMode.CLAMP));
        c.drawRoundRect(rect, 34f, 34f, pBg);

        // Бегущий световой перелив по стеклу
        float gx = -400f + ((android.os.SystemClock.uptimeMillis() % 5500L) / 5500f) * (w + 900f);
        pGlass.setShader(new LinearGradient(gx, 0, gx + 320f, h,
                new int[]{0, Color.argb(6, 255, 255, 255), Color.argb(16, 255, 255, 255), Color.argb(6, 255, 255, 255), 0},
                new float[]{0f, 0.35f, 0.5f, 0.65f, 1f}, Shader.TileMode.CLAMP));
        c.drawRoundRect(rect, 34f, 34f, pGlass);

        float bSpan = w * 2.2f; float bFlow = ((android.os.SystemClock.uptimeMillis() % 14000L) / 14000f) * bSpan; pBorder.setShader(new LinearGradient(bFlow, 0, bFlow + bSpan, h, new int[]{Color.parseColor("#40C4FF"), Color.parseColor("#B388FF"), Color.parseColor("#FF80AB"), Color.parseColor("#FFD740"), Color.parseColor("#69F0AE"), Color.parseColor("#40C4FF")}, null, Shader.TileMode.REPEAT)); pBorder.setAlpha(65); pBorder.setStrokeWidth(7f); c.drawRoundRect(rect, 34f, 34f, pBorder); pBorder.setAlpha(210); pBorder.setStrokeWidth(2.5f); c.drawRoundRect(rect, 34f, 34f, pBorder); pBorder.setShader(null);

        // Индикатор ИК-импульса
        if (pulse > 0.02f) pulse *= 0.88f;
        pDot.setColor(accent);
        pDot.setAlpha((int)(80 + 175 * pulse));
        float botY = h * 0.83f; c.drawCircle(42f, botY - 8f, 8f + 4f * pulse, pDot);

        pTitle.setColor(accent);
        c.drawText(line1, 64f, botY, pTitle);

        pSkin.setColor(accent);
        pSkin.setAlpha(190);
        c.drawText("◈ " + skinName, w - 34f, botY, pSkin);

        float sz = 72f; pMain.setTextSize(sz); while (pMain.measureText(line2) > w - 70f && sz > 34f) { sz -= 2f; pMain.setTextSize(sz); } float span = w * 2.2f; float flow = ((android.os.SystemClock.uptimeMillis() % 14000L) / 14000f) * span; pMain.setShader(new LinearGradient(flow, 0, flow + span, 0, new int[]{Color.parseColor("#40C4FF"), Color.parseColor("#B388FF"), Color.parseColor("#FF80AB"), Color.parseColor("#FFD740"), Color.parseColor("#69F0AE"), Color.parseColor("#40C4FF")}, null, Shader.TileMode.REPEAT)); c.drawText(line2, w / 2f, h * 0.50f, pMain);
        postInvalidateOnAnimation();
    }
}
