package ru.diy.lustra;
import android.content.Context;
import android.graphics.*;
import android.view.*;
public class Lustra3dButton extends View {
    private String title, subtitle;
    private int accentColor, baseTopColor, baseBotColor;
    private boolean isPower = false, isPressed = false, didRepeat = false; private Runnable repeatAct, holdDownAct, holdUpAct; private final Runnable repeatTick = new Runnable() { public void run() { if (isPressed && repeatAct != null) { didRepeat = true; repeatAct.run(); postDelayed(this, 260); } } };
    private float pressAnim = 0f;
    private final Paint pShadow = new Paint(Paint.ANTI_ALIAS_FLAG), pGlow = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pBody = new Paint(Paint.ANTI_ALIAS_FLAG), pBevel = new Paint(Paint.ANTI_ALIAS_FLAG), pMetal = new Paint(Paint.ANTI_ALIAS_FLAG); private final float phase = (float)(Math.random() * 6000);
    private final Paint pStroke = new Paint(Paint.ANTI_ALIAS_FLAG), pText = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pSub = new Paint(Paint.ANTI_ALIAS_FLAG), pIcon = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF(), arcRect = new RectF();
    public Lustra3dButton(Context ctx, String t, String sub, int acc, int topC, int botC) {
        super(ctx); title = t; subtitle = sub; accentColor = acc; baseTopColor = topC; baseBotColor = botC;
        setLayerType(LAYER_TYPE_SOFTWARE, null); setClickable(true);
        pStroke.setStyle(Paint.Style.STROKE); pStroke.setStrokeWidth(2.8f);
        pText.setColor(Color.WHITE); pText.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD)); pText.setTextAlign(Paint.Align.CENTER);
        pSub.setTypeface(Typeface.MONOSPACE); pSub.setTextAlign(Paint.Align.CENTER);
        pIcon.setStyle(Paint.Style.STROKE); pIcon.setStrokeCap(Paint.Cap.ROUND); pIcon.setStrokeWidth(4.5f);
    }
    public void setPowerButton(boolean p) { isPower = p; } public void setLabels(String t, String s) { title = t; subtitle = s; invalidate(); } public void setRepeatAction(Runnable r) { repeatAct = r; } public void setHoldCallbacks(Runnable d, Runnable u) { holdDownAct = d; holdUpAct = u; }
    public void setThemeColors(int acc, int topC, int botC) { accentColor = acc; baseTopColor = topC; baseBotColor = botC; invalidate(); }
    @Override public boolean onTouchEvent(MotionEvent e) {
        if (e.getAction() == MotionEvent.ACTION_DOWN) { isPressed = true; didRepeat = false; invalidate(); if (repeatAct != null) postDelayed(repeatTick, 350); if (holdDownAct != null) holdDownAct.run(); }
        else if (e.getAction() == MotionEvent.ACTION_UP) { isPressed = false; removeCallbacks(repeatTick); invalidate(); if (holdUpAct != null) holdUpAct.run(); else if (!didRepeat) performClick(); }
        else if (e.getAction() == MotionEvent.ACTION_CANCEL) { isPressed = false; removeCallbacks(repeatTick); invalidate(); if (holdUpAct != null) holdUpAct.run(); }
        return true;
    }
    @Override protected void onDraw(Canvas c) {
        float target = isPressed ? 1f : 0f; pressAnim += (target - pressAnim) * 0.45f;
        if (Math.abs(target - pressAnim) > 0.01f) postInvalidateOnAnimation();
        float w = getWidth(), h = getHeight(), pad = 10f, r = 36f, depth = 11f * (1f - pressAnim), offY = pressAnim * 8f;
        if (pressAnim > 0.05f) {
            pGlow.setColor(accentColor); pGlow.setAlpha((int)(160 * pressAnim));
            pGlow.setMaskFilter(new BlurMaskFilter(20f, BlurMaskFilter.Blur.NORMAL));
            rect.set(pad, pad + offY, w - pad, h - pad - 4f); c.drawRoundRect(rect, r, r, pGlow);
        }
        pShadow.setColor(Color.parseColor("#030407")); rect.set(pad, pad + 11f, w - pad, h - pad + 2f); c.drawRoundRect(rect, r, r, pShadow);
        rect.set(pad, pad + offY, w - pad, h - pad - depth);
        pBody.setShader(new LinearGradient(0, rect.top, 0, rect.bottom, baseTopColor, baseBotColor, Shader.TileMode.CLAMP)); c.drawRoundRect(rect, r, r, pBody);
        pBevel.setShader(new LinearGradient(0, rect.top, 0, rect.top + rect.height() * 0.45f, Color.argb(48,255,255,255), 0, Shader.TileMode.CLAMP)); c.drawRoundRect(rect, r, r, pBevel); float mx = -w + (((android.os.SystemClock.uptimeMillis() + (long)phase) % 6500L) / 6500f) * (w * 3f); pMetal.setShader(new LinearGradient(mx, rect.top, mx + w * 0.65f, rect.bottom, new int[]{0, Color.argb(14,255,255,255), Color.argb(34,255,255,255), Color.argb(14,255,255,255), 0}, new float[]{0f, 0.35f, 0.5f, 0.65f, 1f}, Shader.TileMode.CLAMP)); c.drawRoundRect(rect, r, r, pMetal); postInvalidateOnAnimation();
        pStroke.setColor(accentColor); pStroke.setAlpha(isPressed ? 255 : 145); c.drawRoundRect(rect, r, r, pStroke);
        float cx = w / 2f, cy = rect.centerY(), tSize = Math.min(h * 0.26f, w * 0.105f), sSize = Math.min(h * 0.175f, w * 0.072f);
        pText.setTextSize(tSize);
        if (isPower) {
            float tw = pText.measureText(title), iconR = tSize * 0.42f, ix = cx - tw * 0.5f - iconR * 0.8f, iy = cy - tSize * 0.34f;
            pIcon.setColor(accentColor); arcRect.set(ix - iconR, iy - iconR, ix + iconR, iy + iconR);
            c.drawArc(arcRect, -55f, 290f, false, pIcon); c.drawLine(ix, iy - iconR * 1.15f, ix, iy - iconR * 0.1f, pIcon);
            c.drawText(title, cx + iconR * 0.9f, cy - sSize * 0.35f, pText);
        } else { c.drawText(title, cx, cy - sSize * 0.35f, pText); }
        if (subtitle != null && !subtitle.isEmpty()) { pSub.setColor(accentColor); pSub.setTextSize(sSize); c.drawText(subtitle, cx, cy + sSize * 1.15f, pSub); }
    }
}
