package me.zeroeightsix.kami.util;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;

import java.util.Arrays;
import java.util.Iterator;
/**
 * A helper class for condensed, formatted literal {@link Component} creation.
 */
@Deprecated
public class Texts {

    /**
     * Produces a {@link TextComponent} from the given string
     * @param string
     * @return
     */
    public static TextComponent lit(String string) {
        return Component.literal(string);
    }

    public static MutableComponent i(MutableComponent text) {
        return f(ChatFormatting.ITALIC, text);
    }

    public static MutableComponent b(MutableComponent text) {
        return f(ChatFormatting.BOLD, text);
    }

    public static MutableComponent obf(MutableComponent text) {
        return f(ChatFormatting.OBFUSCATED, text);
    }

    public static MutableComponent strike(MutableComponent text) {
        return f(ChatFormatting.STRIKETHROUGH, text);
    }

    public static MutableComponent r(MutableComponent text) {
        return f(ChatFormatting.RESET, text);
    }

    /**
     * Produces a formatted version of the provided text
     * @param formatting
     * @param text
     * @return
     */
    public static MutableComponent f(ChatFormatting formatting, MutableComponent text) {
        return text.formatted(formatting);
    }

    /**
     * Produces a formatted, literal text
     * @param formatting    the formatting to use
     * @param string        the string to use
     * @return              the created text
     */
    public static MutableComponent flit(ChatFormatting formatting, String string) {
        return f(formatting, lit(string));
    }

    public static MutableComponent append(MutableComponent... texts) {
        Iterator<MutableComponent> iterator = Arrays.betweenClosedStream(texts).iterator();
        MutableComponent text = iterator.next();
        while (iterator.hasNext()) {
            //Component no longer has an append function
            text = text.append(iterator.next());
        }
        return text;
    }

}
