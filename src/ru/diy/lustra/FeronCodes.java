package ru.diy.lustra;

import android.content.Context;
import android.hardware.ConsumerIrManager;

public class FeronCodes {
    private final ConsumerIrManager ir;
    public static final int ADDR_B0 = 0xA0;
    public static final int ADDR_B1 = 0xB7;
    public static final int CMD_POWER     = 0xE9;
    public static final int CMD_BRIGHT_UP = 0xAB;
    public static final int CMD_BRIGHT_DN = 0xBC;
    public static final int CMD_COLD      = 0xEF;
    public static final int CMD_WARM_F5   = 0xF5;
    public static final int CMD_NIGHT_EB  = 0xEB;
    public static final int CMD_MODE_AC   = 0xAC;
    public static final int CMD_TIMER_A8  = 0xA8;

    public FeronCodes(Context ctx) {
        ir = (ConsumerIrManager) ctx.getSystemService(Context.CONSUMER_IR_SERVICE);
    }

    public boolean hasIr() {
        return ir != null && ir.hasIrEmitter();
    }

    public void sendFeron(int cmd) {
        if (!hasIr()) return;
        int[] bytes = {ADDR_B0, ADDR_B1, cmd & 0xFF, (~cmd) & 0xFF};
        int[] p = new int[67];
        int idx = 0;
        p[idx++] = 9000; p[idx++] = 4500;
        for (int b : bytes) {
            for (int bit = 0; bit < 8; bit++) {
                p[idx++] = 562;
                p[idx++] = (((b >> bit) & 1) == 1) ? 1687 : 562;
            }
        }
        p[idx] = 562;
        ir.transmit(38000, p);
    }
}
