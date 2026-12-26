package fakebal;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.Component;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.*;

public class FakeBal implements ClientModInitializer {
    public static String amount = null;
    private static final Pattern MONEY =
        Pattern.compile("(Money\\s*:?\\s*)([0-9][0-9.,]*[KMBT]?)", Pattern.CASE_INSENSITIVE);

    @Override
    public void onInitializeClient() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, access) ->
            dispatcher.register(literal("fakebal")
                .then(argument("amount", StringArgumentType.word()).executes(ctx -> {
                    String s = StringArgumentType.getString(ctx, "amount");
                    amount = s.equalsIgnoreCase("off") ? null : s;
                    ctx.getSource().sendFeedback(Component.literal("FakeBal: " + s));
                    return 1;
                }))));
    }

    /** Swaps the number after "Money", keeping the server's colours. */
    public static MutableComponent rewrite(MutableComponent original) {
        if (amount == null) return original;
        Matcher m = MONEY.matcher(original.getString());
        if (!m.find()) return original;
        int start = m.start(2), end = m.end(2);
        MutableComponent out = Component.empty();
        int[] pos = {0};
        original.visit((style, part) -> {
            int from = pos[0], to = from + part.length();
            if (from < start)
                out.append(Component.literal(part.substring(0, Math.min(to, start) - from)).withStyle(style));
            if (start >= from && start < to)
                out.append(Component.literal(amount).withStyle(style));
            if (to > end)
                out.append(Component.literal(part.substring(Math.max(from, end) - from)).withStyle(style));
            pos[0] = to;
            return Optional.empty();
        }, Style.EMPTY);
        return out;
    }
}
