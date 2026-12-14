package me.zeroeightsix.kami.util;

import me.zeroeightsix.kami.gui.windows.Settings;
import net.minecraft.client.Minecraft;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;
public class Bind {

    final boolean ctrl;
    final boolean alt;
    final boolean shift;

    public final Code code;

    public boolean pressed = false;

    public Bind(boolean ctrl, boolean alt, boolean shift, Code code) {
        this.ctrl = ctrl;
        this.alt = alt;
        this.shift = shift;
        this.code = code;
    }

    public boolean isCtrl() {
        return ctrl;
    }

    public boolean isAlt() {
        return alt;
    }

    public boolean isShift() {
        return shift;
    }

    public static Bind none() {
        return new Bind(false, false, false, Code.none());
    }

    public boolean isDown() {
        return pressed && (!Settings.INSTANCE.getModifiersEnabled() || (isShift() == isShiftDown()) && (isCtrl() == isCtrlDown()) && (isAlt() == isAltDown()));
    }

    public static boolean isShiftDown() {
        return Minecraft.getInstance().hasShiftDown();
    }

    public static boolean isCtrlDown() {
        return Minecraft.getInstance().hasControlDown();
    }

    public static boolean isAltDown() {
        return Minecraft.getInstance().hasAltDown();
    }

    public String capitalise(String str) {
        if (str.isEmpty()) return "";
        return Character.toUpperCase(str.charAt(0)) + (str.length() != 1 ? str.substring(1).toLowerCase() : "");
    }

    @Override
    public String toString() {
        return ((code.keysym && code.key == -1) || (!code.keysym && code.scan == -1)) ?
                "None" :
                (isCtrl() ? "Ctrl+" : "") +
                        (isAlt() ? "Alt+" : "") +
                        (isShift() ? "Shift+" : "") +
                        capitalise(code.toString());
    }

    /**
     * @param key      the key keycode
     * @param scancode the key scancode
     * @param pressed  whether or not the key is pressed
     * @return `true` if this bind matches up with the provided parameters
     */
    public boolean update(int key, int scancode, boolean pressed) {
        if ((code.keysym && code.key == key && key != -1) || (!code.keysym && code.scan == scancode && scancode != -1)) {
            this.pressed = pressed;
            return true;
        }
        return false;
    }

    public static class Code {
        public final boolean keysym;
        public final int key;
        public final int scan;
        public final String translationKey;

        public Code(boolean keysym, int key, int scan, String translationKey) {
            this.keysym = keysym;
            this.key = key;
            this.scan = scan;
            this.translationKey = translationKey;
        }

        /**
         * Since 26.x keys are identified by a single (SDL scancode based) value, so every keyboard bind is a "keysym" bind.
         */
        public Code(@NotNull InputConstants.Key keyCode) {
            this.keysym = true;
            this.key = keyCode.getValue();
            this.scan = -1;
            this.translationKey = keyCode.getName();
        }

        public static Code none() {
            return new Code(true, -1, -1, "key.keyboard.unknown");
        }

        @Override
        public String toString() {
            if (key == -1) return Component.translatable(translationKey).getString();
            return InputConstants.Type.KEYBOARD.getOrCreate(key).getDisplayName().getString();
        }
    }

}
