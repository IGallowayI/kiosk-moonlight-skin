// SPDX-License-Identifier: Apache-2.0
package skin.moonlight;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.drawable.GradientDrawable;
import android.os.SystemClock;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.List;
import me.jxl.kiosk.plugins.KsTheme;

/**
 * Full screen: the moon on the left with who is speaking under it, the conversation on the right.
 * Docked: a card with a small moon beside the conversation. On a portrait screen the full look stacks.
 */
final class SkinView extends FrameLayout {
    private static final float DEFAULT_BACKGROUND = 0.94f;

    private final SkinController c;
    private final boolean docked;
    private final Moon emblem;
    private final TextView who;
    private final TextView caption;
    private final TextView said;
    private final TextView answered;
    private final TextView did;
    private final View rule;
    /** The night sky behind everything in the full screen look. Null when docked. */
    private final Sky snow;
    private final LinearLayout card;
    /** The conversation's panel in the full screen look. Null when docked. */
    private final LinearLayout content;
    private KsTheme ksTheme;

    /** The palette in use, read by the moon and the sky. */
    private int ink, muted, soft, accent, second, ground, body, shade, face, blush;
    private boolean darkNow = true;
    /** The speaker the moon last smiled at, so she greets each person once a turn. */
    private String greeted = "";

    SkinView(Context context, KsTheme theme, SkinController controller, boolean docked) {
        super(context);
        this.c = controller;
        this.ksTheme = theme;
        this.docked = docked;
        emblem = new Moon(context);
        who = new TextView(context);
        caption = new TextView(context);
        said = new TextView(context);
        answered = new TextView(context);
        did = new TextView(context);
        rule = new View(context);
        int screenWidth = context.getResources().getDisplayMetrics().widthPixels;
        int screenHeight = context.getResources().getDisplayMetrics().heightPixels;

        if (docked) {
            card = new LinearLayout(context);
            card.setOrientation(LinearLayout.HORIZONTAL);
            card.setGravity(Gravity.CENTER_VERTICAL);
            int size = theme.px(76);
            card.addView(emblem, new LinearLayout.LayoutParams(size, size));
            LinearLayout words = new LinearLayout(context);
            words.setOrientation(LinearLayout.VERTICAL);
            said.setMaxLines(1);
            said.setEllipsize(TextUtils.TruncateAt.END);
            answered.setMaxLines(3);
            answered.setEllipsize(TextUtils.TruncateAt.END);
            words.addView(said);
            words.addView(answered);
            LinearLayout.LayoutParams wordsParams = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1);
            wordsParams.leftMargin = theme.px(16);
            card.addView(words, wordsParams);
            content = null;
            snow = null;
            int width = Math.min(theme.px(600), screenWidth - theme.px(48));
            addView(card, new FrameLayout.LayoutParams(width, FrameLayout.LayoutParams.WRAP_CONTENT));
        } else {
            card = null;
            snow = new Sky(context);
            addView(snow, new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
            boolean portrait = screenHeight > screenWidth;
            LinearLayout row = new LinearLayout(context);
            row.setOrientation(portrait ? LinearLayout.VERTICAL : LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER);

            // The character: the moon, then who is speaking and what she is doing.
            LinearLayout character = new LinearLayout(context);
            character.setOrientation(LinearLayout.VERTICAL);
            character.setGravity(Gravity.CENTER);
            int side = portrait ? Math.min(screenWidth, screenHeight) / 2 : Math.min(screenWidth * 36 / 100, screenHeight * 70 / 100);
            character.addView(emblem, new LinearLayout.LayoutParams(side, side));
            who.setGravity(Gravity.CENTER);
            caption.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams whoLine = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            whoLine.topMargin = theme.px(10);
            character.addView(who, whoLine);
            LinearLayout.LayoutParams captionLine = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            captionLine.topMargin = theme.px(4);
            character.addView(caption, captionLine);

            // The content: what was said, the answer as it arrives, and what was done.
            content = new LinearLayout(context);
            content.setOrientation(LinearLayout.VERTICAL);
            content.setGravity(portrait ? Gravity.CENTER_HORIZONTAL : Gravity.CENTER_VERTICAL);
            answered.setMaxLines(portrait ? 7 : 7);
            answered.setEllipsize(TextUtils.TruncateAt.END);
            said.setMaxLines(3);
            said.setEllipsize(TextUtils.TruncateAt.END);
            did.setMaxLines(4);
            did.setEllipsize(TextUtils.TruncateAt.END);
            LinearLayout.LayoutParams wide = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            content.addView(said, wide);
            LinearLayout.LayoutParams answerLine = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            answerLine.topMargin = theme.px(14);
            content.addView(answered, answerLine);
            LinearLayout.LayoutParams didLine = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            didLine.topMargin = theme.px(18);
            content.addView(did, didLine);

            if (portrait) {
                row.addView(character, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 5));
                LinearLayout.LayoutParams contentParams = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 6);
                row.addView(content, contentParams);
                rule.setVisibility(GONE);
            } else {
                row.addView(character, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 42));
                LinearLayout.LayoutParams ruleParams = new LinearLayout.LayoutParams(Math.max(1, theme.px(1)), screenHeight * 44 / 100);
                row.addView(rule, ruleParams);
                LinearLayout.LayoutParams contentParams = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 58);
                contentParams.leftMargin = theme.px(28);
                row.addView(content, contentParams);
            }
            int inside = theme.px(28);
            content.setPadding(inside, inside, inside, inside);
            int pad = theme.px(24);
            row.setPadding(pad, pad, theme.px(36), pad);
            addView(row, new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        }
        restyle();
        refresh();
    }

    void restyle(KsTheme next) {
        ksTheme = next;
        restyle();
    }

    /** Posted from the worker thread. A fault here would end the app, so it is caught and reported. */
    void restyleSafely() {
        try {
            restyle();
        } catch (RuntimeException | LinkageError problem) {
            c.fault("restyling", problem);
        }
    }

    void refreshSafely() {
        try {
            refresh();
        } catch (RuntimeException | LinkageError problem) {
            c.fault("showing the words", problem);
        }
    }

    /** Moonlight gold for the household, rose for one chosen person and silver for a guest. */
    private int glowFor(boolean dark) {
        String name = c.speaker;
        if (name.isEmpty()) return dark ? 0xFFB9B4CC : 0xFF8A849C;
        if (!c.roseFor.isEmpty() && name.equalsIgnoreCase(c.roseFor)) return dark ? 0xFFFF8FAB : 0xFFD4527A;
        return dark ? 0xFFFFC27A : 0xFFD98A2B;
    }

    /** Theme picks the palette, Background the backdrop's opacity, Text size scales every line. */
    void restyle() {
        boolean dark = "dark".equals(c.theme) || (!"light".equals(c.theme) && ksTheme.isDark());
        darkNow = dark;
        int backdrop = dark ? 0xFF160F24 : 0xFFFBF4EE;
        ground = backdrop;
        ink = dark ? 0xFFF7EEE8 : 0xFF2B1B30;
        muted = dark ? 0xFFB7A8BA : 0xFF6B5A70;
        soft = dark ? 0xFF8A789A : 0xFFB79A8C;
        body = dark ? 0xFFFFF2D8 : 0xFFFFE7B0;
        shade = dark ? 0xFFE6CFAE : 0xFFEFC580;
        face = 0xFF3B2545;
        blush = dark ? 0xFFFF8E8E : 0xFFF07A7A;
        second = dark ? 0xFFFFD98A : 0xFFD99A2B;
        accent = glowFor(dark);
        float scale = c.textScale;
        if (docked) {
            GradientDrawable bubble = new GradientDrawable();
            bubble.setColor(dark ? 0xFF221733 : 0xFFFFFFFF);
            bubble.setCornerRadius(ksTheme.px(ksTheme.radiusCard()));
            bubble.setStroke(Math.max(1, ksTheme.px(1)), dark ? 0x33FFFFFF : 0x1F000000);
            card.setBackground(bubble);
            int pad = ksTheme.px(14);
            card.setPadding(pad, pad, ksTheme.px(20), pad);
            ksTheme.styleText(said, 14 * scale, 400, "onSurfaceVariant");
            ksTheme.styleText(answered, 18 * scale, 500, "onSurface");
        } else {
            float opacity = c.background != null ? c.background.floatValue() : DEFAULT_BACKGROUND;
            if (c.solidBackdrop) opacity = Math.max(opacity, DEFAULT_BACKGROUND);
            setBackgroundColor(alpha(backdrop, opacity));
            ksTheme.styleText(who, 28 * scale, 500, "onSurface");
            ksTheme.styleText(caption, 18 * scale, 400, "onSurfaceVariant");
            ksTheme.styleText(said, 22 * scale, 400, "onSurfaceVariant");
            ksTheme.styleText(answered, 38 * scale, 500, "onSurface");
            ksTheme.styleText(did, 17 * scale, 400, "onSurfaceVariant");
            who.setTextColor(accent);
            caption.setTextColor(muted);
            did.setTextColor(muted);
            did.setLineSpacing(ksTheme.px(4), 1f);
            answered.setLineSpacing(ksTheme.px(4), 1f);
            rule.setBackgroundColor(dark ? 0x26FFFFFF : 0x1F000000);
            // A panel of the skin's own ground behind the words, so they read whatever shows through the backdrop.
            GradientDrawable panel = new GradientDrawable();
            panel.setColor(alpha(backdrop, 0.86f));
            panel.setCornerRadius(ksTheme.px(ksTheme.radiusCard()));
            content.setBackground(panel);
        }
        said.setTextColor(muted);
        answered.setTextColor(ink);
        emblem.invalidate();
        if (snow != null) snow.invalidate();
    }

    /** New words, a new speaker or a changed setting. */
    void refresh() {
        String command = c.command;
        String answer = c.answer;
        List<String> tools = c.tools;
        String lastTool = tools.isEmpty() ? "" : tools.get(tools.size() - 1);
        said.setText(command.isEmpty() ? "" : "“" + command + "”");
        said.setVisibility(command.isEmpty() ? GONE : VISIBLE);
        // Who is speaking is only known once the request has been heard. She smiles at each person once a turn.
        boolean heard = !command.isEmpty();
        if (!heard) {
            greeted = "";
        } else if (!c.speaker.isEmpty() && !c.speaker.equals(greeted)) {
            greeted = c.speaker;
            emblem.cheer();
        }
        int before = accent;
        accent = glowFor(darkNow);
        if (docked) {
            // Before there are words, the card says what she is doing, so it is never an empty box.
            String state = c.state;
            String doing = "listening".equals(state) ? "I’m listening…" : "processing".equals(state) ? "Let me think…" : "";
            boolean words = !answer.isEmpty() || !lastTool.isEmpty();
            answered.setText(!answer.isEmpty() ? answer : !lastTool.isEmpty() ? lastTool : doing);
            answered.setTextColor(words ? ink : muted);
            answered.setVisibility(words || !doing.isEmpty() ? VISIBLE : GONE);
            return;
        }
        answered.setText(answer);
        answered.setVisibility(answer.isEmpty() ? GONE : VISIBLE);
        StringBuilder lines = new StringBuilder();
        if (c.showTools) {
            for (String line : tools) {
                if (lines.length() > 0) lines.append('\n');
                lines.append("•  ").append(line);
            }
        }
        did.setText(lines.toString());
        did.setVisibility(lines.length() == 0 ? GONE : VISIBLE);
        boolean known = c.showSpeaker && c.nameAllowed && !c.matching && heard;
        who.setText(known ? (c.speaker.isEmpty() ? c.guestLabel : c.speaker) : "");
        who.setVisibility(known ? VISIBLE : INVISIBLE);
        if (accent != before) who.setTextColor(accent);
    }

    private static final int HAT_RED = 0xFFD9473F;
    private static final int WHITE = 0xFFFFFFFF;

    private static int alpha(int color, float a) {
        return Color.argb(Math.round(255 * Math.max(0, Math.min(1, a))), Color.red(color), Color.green(color), Color.blue(color));
    }

    /** A colour part of the way from one to another. */
    private static int mix(int from, int to, float t) {
        float k = Math.max(0, Math.min(1, t));
        return Color.argb(255, Math.round(Color.red(from) + (Color.red(to) - Color.red(from)) * k),
                Math.round(Color.green(from) + (Color.green(to) - Color.green(from)) * k),
                Math.round(Color.blue(from) + (Color.blue(to) - Color.blue(from)) * k));
    }

    /**
     * The moon. She blinks and drifts at rest, opens her eyes wide while listening, glances away with stars in
     * orbit while thinking, and talks with the answer's own loudness. Her glow takes the speaker's colour, and
     * rings of light ripple out from her with either voice. Nothing jumps: every value eases toward its target.
     */
    private final class Moon extends View {
        private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF box = new RectF();
        private final Path shape = new Path();
        private float lv, listen, think, speak, sweep, talk, joy, gazeX, gazeY;
        /** The loudest recent level, so a quiet microphone or a quiet voice still moves her. */
        private float peak = 0.15f;
        /** The level over the last second or so, newest first. The ripples are drawn from it. */
        private final float[] heard = new float[72];
        private float sinceSample;
        private long last, joyUntil, rideStart;
        private String lastCaption = "";
        private boolean broken;
        /** Craters, in units of her radius: x, y, size. Kept clear of the face. */
        private final float[] CRATERS = {0.56f, -0.46f, 0.12f, -0.62f, -0.36f, 0.07f, -0.30f, 0.68f, 0.09f, 0.42f, 0.62f, 0.05f};
        /** Three small stars that keep her company at rest: x, y in units of her radius, then size. */
        private final float[] COMPANY = {1.30f, -0.78f, 0.075f, -1.38f, -0.40f, 0.055f, 1.18f, 0.92f, 0.045f};

        Moon(Context context) {
            super(context);
            stroke.setStyle(Paint.Style.STROKE);
            stroke.setStrokeCap(Paint.Cap.ROUND);
            stroke.setStrokeJoin(Paint.Join.ROUND);
            fill.setStyle(Paint.Style.FILL);
        }

        /** A happy squint for a moment. Called on the main thread. */
        void cheer() {
            joyUntil = SystemClock.uptimeMillis() + 1500;
        }

        @Override protected void onDraw(Canvas canvas) {
            if (broken) return;
            try {
                paint(canvas);
            } catch (RuntimeException | LinkageError problem) {
                broken = true;          // stop drawing instead of ending the app
                c.fault("drawing the moon", problem);
                return;
            }
            postInvalidateOnAnimation();
        }

        /** The level heard a while ago: 0 is now, 1 is the oldest kept. */
        private float heardAt(float age) {
            float at = Math.max(0, Math.min(1, age)) * (heard.length - 1);
            int low = (int) at;
            int high = Math.min(heard.length - 1, low + 1);
            return heard[low] + (heard[high] - heard[low]) * (at - low);
        }

        /** A four pointed star. */
        private void sparkle(Canvas canvas, float x, float y, float size, int color) {
            shape.rewind();
            for (int k = 0; k < 8; k++) {
                double a = -Math.PI / 2 + k * Math.PI / 4;
                float reach = k % 2 == 0 ? size : size * 0.30f;
                float sx = x + reach * (float) Math.cos(a), sy = y + reach * (float) Math.sin(a);
                if (k == 0) shape.moveTo(sx, sy);
                else shape.lineTo(sx, sy);
            }
            shape.close();
            fill.setColor(color);
            canvas.drawPath(shape, fill);
        }

        /** Stars circling her while she thinks, on a slightly tilted ring that stays clear of her face. */
        private void orbit(Canvas canvas, float cx, float cy, float R) {
            for (int i = 0; i < 5; i++) {
                double a = Math.toRadians(sweep + i * 72);
                float ox = (float) Math.cos(a) * R * 1.46f, oy = (float) Math.sin(a) * R * 1.30f;
                float x = cx + ox * 0.951f + oy * 0.309f, y = cy - ox * 0.309f + oy * 0.951f;
                sparkle(canvas, x, y, R * (0.075f + 0.03f * ((i * 7) % 3)), alpha(i % 2 == 0 ? second : accent, think));
            }
        }

        private void paint(Canvas canvas) {
            long now = SystemClock.uptimeMillis();
            boolean festive = c.festive;
            float dt = last == 0 ? 0.016f : Math.min(0.1f, (now - last) / 1000f);
            last = now;
            String state = c.state;
            float ease = Math.min(1, dt * 9);
            // Follow the level closely, measured against the loudest it has recently been.
            float raw = c.reactive ? Math.max(0, Math.min(1, c.level)) : 0;
            peak = Math.max(0.06f, Math.max(raw, peak - dt * 0.10f * peak));
            float loud = raw < 0.015f ? 0 : (float) Math.pow(Math.min(1, raw / peak), 0.8);
            lv += (loud - lv) * Math.min(1, dt * (loud > lv ? 40 : 18));
            // Sixty samples a second, whatever the screen's frame rate, so the ripples always travel at one speed.
            sinceSample += dt;
            while (sinceSample >= 1f / 60f) {
                sinceSample -= 1f / 60f;
                System.arraycopy(heard, 0, heard, 1, heard.length - 1);
                heard[0] = lv;
            }
            listen += (("listening".equals(state) ? 1 : 0) - listen) * ease;
            think += (("processing".equals(state) ? 1 : 0) - think) * ease;
            speak += (("responding".equals(state) ? 1 : 0) - speak) * ease;
            joy += ((now < joyUntil ? 1 : 0) - joy) * Math.min(1, dt * 10);
            talk += (speak * lv - talk) * Math.min(1, dt * 30);
            sweep = (sweep + dt * 75) % 360;
            float breath = (float) (0.5 - 0.5 * Math.cos((now % 4200) / 4200.0 * Math.PI * 2));
            float active = Math.max(listen, speak);

            float cx = getWidth() / 2f, mid = getHeight() / 2f;
            float r = Math.min(cx, mid) * 0.94f;
            // She drifts a little, and sits lower when there is a hat to make room for.
            float cy = docked ? mid : mid + (float) Math.sin(now / 2600.0) * r * 0.014f + (festive ? r * 0.07f : 0);
            float R = r * (docked ? 0.72f : 0.50f) * (1f + 0.012f * breath + 0.035f * listen + 0.03f * talk + 0.03f * joy);
            float thin = docked ? Math.max(1.5f, ksTheme.px(1.7f)) : ksTheme.px(1.5f);

            // The skin's own ground behind her, so she reads whatever shows through the backdrop.
            if (!docked) {
                fill.setColor(alpha(ground, 0.90f));
                canvas.drawCircle(cx, mid, Math.min(cx, mid), fill);
            }

            // Her glow, in the speaker's colour. It swells with either voice and when she is pleased to see you.
            float reach = Math.min(r - R, R * 0.9f);
            float swell = Math.max(active * lv, joy);
            for (int i = 5; i >= 1; i--) {
                fill.setColor(alpha(accent, (0.05f + 0.045f * active * lv + 0.025f * breath + 0.06f * joy + 0.03f * think) / i * 1.7f));
                canvas.drawCircle(cx, cy, R + reach * (i / 5f) * (0.55f + 0.45f * swell), fill);
            }

            if (!docked) {
                // Either voice: rings of light. The newest sound is the ring nearest her and older sound is further
                // out, so every syllable ripples away from her. Silence leaves the sky still.
                if (active > 0.02f) {
                    int tint = speak > listen ? second : accent;
                    float from = R * 1.08f, to = r * 0.92f;
                    for (int k = 0; k < 9; k++) {
                        float u = k / 8f;
                        float was = heardAt(u);
                        if (was < 0.02f) continue;
                        stroke.setStrokeWidth(thin * (0.8f + 1.6f * was));
                        stroke.setColor(alpha(tint, active * was * (1f - 0.75f * u) * 0.55f));
                        canvas.drawCircle(cx, cy, from + (to - from) * u, stroke);
                    }
                }
                // Three small stars keep her company, and give way to the orbit while she thinks.
                for (int i = 0; i < COMPANY.length; i += 3) {
                    float twinkle = (float) (0.55 + 0.45 * Math.sin(now / 700.0 + i * 2.3));
                    sparkle(canvas, cx + COMPANY[i] * R, cy + COMPANY[i + 1] * R, COMPANY[i + 2] * R * (0.8f + 0.4f * twinkle),
                            alpha(second, (1f - think) * (0.35f + 0.55f * twinkle)));
                }
                if (think > 0.02f) orbit(canvas, cx, cy, R);
            }

            // Her body: a shaded disc with a lit one set a little up and to the left, then a few craters.
            int skin = mix(body, accent, 0.10f + 0.10f * joy);
            fill.setColor(mix(shade, accent, 0.10f));
            canvas.drawCircle(cx, cy, R, fill);
            fill.setColor(skin);
            canvas.drawCircle(cx - R * 0.04f, cy - R * 0.04f, R * 0.94f, fill);
            if (!darkNow) {
                stroke.setStrokeWidth(Math.max(thin, R * 0.018f));
                stroke.setColor(alpha(mix(shade, face, 0.25f), 0.8f));
                canvas.drawCircle(cx, cy, R, stroke);
            }
            if (!docked) {
                fill.setColor(alpha(shade, 0.60f));
                for (int i = 0; i < CRATERS.length; i += 3) canvas.drawCircle(cx + CRATERS[i] * R, cy + CRATERS[i + 1] * R, CRATERS[i + 2] * R, fill);
            }

            // The sleigh's place in the sky, worked out before her face so her eyes can follow it.
            boolean riding = festive && c.merry && !docked;
            if (!riding) rideStart = 0;
            else if (rideStart == 0) rideStart = now;
            float rideU = riding ? ((now - rideStart) % 9000) / 5200f : 2;
            boolean aloft = rideU <= 1;
            float rideX = cx - r + 2 * r * rideU;
            float rideY = mid - r * (0.60f + 0.29f * (float) Math.sin(Math.PI * rideU));

            // Where she looks: up and away while thinking, at the sleigh while it passes, otherwise at you.
            float wantX = 0.09f * think, wantY = -0.09f * think;
            if (aloft) {
                float dx = rideX - cx, dy = rideY - cy;
                float far = (float) Math.sqrt(dx * dx + dy * dy);
                if (far > 1) {
                    wantX = 0.10f * dx / far;
                    wantY = 0.10f * dy / far;
                }
            }
            gazeX += (wantX - gazeX) * Math.min(1, dt * 7);
            gazeY += (wantY - gazeY) * Math.min(1, dt * 7);

            // Cheeks, rosier while she talks and when she is pleased.
            fill.setColor(alpha(blush, 0.16f + 0.22f * speak + 0.34f * joy));
            canvas.drawCircle(cx - R * 0.54f, cy + R * 0.20f, R * 0.14f, fill);
            canvas.drawCircle(cx + R * 0.54f, cy + R * 0.20f, R * 0.14f, fill);

            // Eyes. A blink now and then on two unrelated beats, wide while listening, a happy squint when pleased.
            float blinkA = (now % 4700) < 150 ? 1f - (float) Math.sin(Math.PI * (now % 4700) / 150.0) : 1f;
            float blinkB = (now % 7300) < 150 ? 1f - (float) Math.sin(Math.PI * (now % 7300) / 150.0) : 1f;
            float open = Math.max(0.08f, Math.min(blinkA, blinkB));
            float eyeW = R * 0.115f * (1f + 0.10f * listen), eyeH = R * 0.160f * (1f + 0.22f * listen) * open;
            float eyeY = cy - R * 0.10f + gazeY * R;
            for (int side = -1; side <= 1; side += 2) {
                float ex = cx + side * R * 0.30f + gazeX * R;
                if (joy > 0.5f) {
                    box.set(ex - R * 0.13f, eyeY - R * 0.10f, ex + R * 0.13f, eyeY + R * 0.16f);
                    stroke.setStrokeWidth(R * 0.055f);
                    stroke.setColor(face);
                    canvas.drawArc(box, 205, 130, false, stroke);
                } else {
                    box.set(ex - eyeW, eyeY - eyeH, ex + eyeW, eyeY + eyeH);
                    fill.setColor(face);
                    canvas.drawOval(box, fill);
                    if (open > 0.6f) {
                        fill.setColor(alpha(WHITE, 0.92f));
                        canvas.drawCircle(ex - eyeW * 0.30f + gazeX * R * 0.3f, eyeY - eyeH * 0.36f, eyeW * 0.34f, fill);
                    }
                }
            }

            // Her mouth: a smile whose lower lip drops with the answer's own loudness, and a small one while thinking.
            float gap = R * 0.26f * talk;
            float half = R * (0.20f + 0.04f * joy - 0.05f * talk) * (1f - 0.40f * think);
            float dip = R * (0.11f + 0.05f * joy) * (1f - 0.70f * think) * (1f - 0.45f * talk);
            float my = cy + R * 0.33f;
            shape.rewind();
            shape.moveTo(cx - half, my);
            shape.quadTo(cx, my + 2 * dip, cx + half, my);
            shape.quadTo(cx, my + 2 * dip + 2 * gap, cx - half, my);
            shape.close();
            if (gap > R * 0.012f) {
                fill.setColor(face);
                canvas.drawPath(shape, fill);
            }
            stroke.setStrokeWidth(R * 0.05f);
            stroke.setColor(face);
            canvas.drawPath(shape, stroke);

            if (festive && !docked) hat(canvas, cx, cy, R, thin);
            if (aloft) sleigh(canvas, rideX, rideY, r, rideU, now);

            if (!docked) {
                String want = "listening".equals(state) ? "I’m listening" : "processing".equals(state) ? "Let me think…" : "";
                if (!want.equals(lastCaption)) {
                    lastCaption = want;
                    final String text = want;
                    caption.post(() -> caption.setText(text));      // never change a layout while drawing
                }
            }
        }

        /** A Santa hat, worn at a tilt. */
        private void hat(Canvas canvas, float cx, float cy, float R, float thin) {
            canvas.save();
            canvas.rotate(-16, cx, cy);
            float brim = cy - R * 0.80f;
            shape.rewind();
            shape.moveTo(cx - R * 0.56f, brim);
            shape.quadTo(cx - R * 0.26f, cy - R * 1.74f, cx + R * 0.80f, cy - R * 1.26f);
            shape.quadTo(cx + R * 0.36f, cy - R * 1.26f, cx + R * 0.56f, brim);
            shape.close();
            fill.setColor(HAT_RED);
            canvas.drawPath(shape, fill);
            // The fur brim and the bobble, with a faint edge so they read on a light ground too.
            stroke.setStrokeWidth(R * 0.20f + thin * 1.2f);
            stroke.setColor(alpha(face, 0.16f));
            canvas.drawLine(cx - R * 0.56f, brim, cx + R * 0.56f, brim, stroke);
            stroke.setStrokeWidth(R * 0.20f);
            stroke.setColor(WHITE);
            canvas.drawLine(cx - R * 0.56f, brim, cx + R * 0.56f, brim, stroke);
            fill.setColor(alpha(face, 0.16f));
            canvas.drawCircle(cx + R * 0.82f, cy - R * 1.25f, R * 0.14f + thin * 0.6f, fill);
            fill.setColor(WHITE);
            canvas.drawCircle(cx + R * 0.82f, cy - R * 1.25f, R * 0.14f, fill);
            canvas.restore();
        }

        /** A sleigh and two reindeer crossing the sky above her, drawn facing the way they fly. */
        private void sleigh(Canvas canvas, float x, float y, float r, float u, long now) {
            float show = Math.min(1, (float) Math.sin(Math.PI * u) * 5);
            if (show <= 0.01f) return;
            float s = r * 0.048f;
            int tone = alpha(darkNow ? second : face, show);
            double climb = Math.atan2(-r * 0.29 * Math.PI * Math.cos(Math.PI * u), 2 * r);
            canvas.save();
            canvas.translate(x, y);
            canvas.rotate((float) Math.toDegrees(climb), 0, 0);
            // A trail of stardust behind.
            for (int j = 0; j < 6; j++) {
                float fade = 1f - j / 6f;
                float bob = (float) Math.sin(now / 160.0 + j * 1.7) * s * 0.5f;
                fill.setColor(alpha(second, show * fade * 0.8f));
                canvas.drawCircle(-7.6f * s - j * 1.4f * s, bob, s * (0.34f * fade + 0.10f), fill);
            }
            // The sleigh, its runner and its driver.
            shape.rewind();
            shape.moveTo(-6.5f * s, -1.2f * s);
            shape.lineTo(-6.3f * s, 0.4f * s);
            shape.lineTo(-3.4f * s, 0.4f * s);
            shape.quadTo(-2.6f * s, 0.3f * s, -2.7f * s, -0.9f * s);
            shape.lineTo(-3.3f * s, -0.2f * s);
            shape.lineTo(-5.6f * s, -0.2f * s);
            shape.close();
            fill.setColor(tone);
            canvas.drawPath(shape, fill);
            stroke.setStrokeWidth(s * 0.20f);
            stroke.setColor(tone);
            canvas.drawLine(-6.7f * s, 0.9f * s, -3.0f * s, 0.9f * s, stroke);
            canvas.drawLine(-3.0f * s, 0.9f * s, -2.5f * s, 0.45f * s, stroke);
            canvas.drawLine(-5.9f * s, 0.4f * s, -5.9f * s, 0.9f * s, stroke);
            canvas.drawLine(-3.8f * s, 0.4f * s, -3.8f * s, 0.9f * s, stroke);
            fill.setColor(alpha(HAT_RED, show));
            canvas.drawCircle(-4.9f * s, -0.7f * s, 0.55f * s, fill);
            fill.setColor(tone);
            canvas.drawCircle(-4.7f * s, -1.5f * s, 0.32f * s, fill);
            // The reins, then the team. The one in front has a red nose.
            stroke.setStrokeWidth(s * 0.12f);
            canvas.drawLine(-3.0f * s, -0.5f * s, 4.2f * s, -0.3f * s, stroke);
            for (int k = 0; k < 2; k++) {
                float at = k * 3.4f * s;
                float stride = (float) Math.sin(now / 130.0 + k * 1.3);
                box.set(at - 1.1f * s, -0.45f * s, at + 1.1f * s, 0.45f * s);
                fill.setColor(tone);
                canvas.drawOval(box, fill);
                stroke.setStrokeWidth(s * 0.42f);
                canvas.drawLine(at + 0.9f * s, -0.2f * s, at + 1.5f * s, -1.0f * s, stroke);
                canvas.drawCircle(at + 1.68f * s, -1.1f * s, 0.38f * s, fill);
                stroke.setStrokeWidth(s * 0.15f);
                canvas.drawLine(at + 1.6f * s, -1.4f * s, at + 1.25f * s, -2.0f * s, stroke);
                canvas.drawLine(at + 1.6f * s, -1.4f * s, at + 1.85f * s, -2.0f * s, stroke);
                stroke.setStrokeWidth(s * 0.20f);
                canvas.drawLine(at + 0.8f * s, 0.3f * s, at + (0.8f + 0.7f * stride) * s, 1.3f * s, stroke);
                canvas.drawLine(at + 0.6f * s, 0.3f * s, at + (0.6f + 0.4f * stride) * s, 1.3f * s, stroke);
                canvas.drawLine(at - 0.8f * s, 0.3f * s, at - (0.8f + 0.7f * stride) * s, 1.3f * s, stroke);
                canvas.drawLine(at - 0.6f * s, 0.3f * s, at - (0.6f + 0.4f * stride) * s, 1.3f * s, stroke);
                if (k == 1) {
                    fill.setColor(alpha(HAT_RED, show));
                    canvas.drawCircle(at + 2.08f * s, -1.05f * s, 0.22f * s, fill);
                }
            }
            canvas.restore();
        }
    }

    /**
     * The night sky behind the moon and the words: a scatter of stars that twinkle slowly, and snow while seasonal
     * touches are on. Both are sparse and both brighten a little with the voice.
     */
    private final class Sky extends View {
        private static final int FLAKES = 64, STARS = 44;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final float[] x = new float[FLAKES], y = new float[FLAKES], size = new float[FLAKES], fall = new float[FLAKES], sway = new float[FLAKES];
        private final float[] starX = new float[STARS], starY = new float[STARS], starSize = new float[STARS];
        private boolean placed, broken;
        private long last;

        Sky(Context context) {
            super(context);
            paint.setStyle(Paint.Style.FILL);
        }

        @Override protected void onDraw(Canvas canvas) {
            if (broken) return;
            try {
                night(canvas);
            } catch (RuntimeException | LinkageError problem) {
                broken = true;
                c.fault("drawing the sky", problem);
                return;
            }
            postInvalidateOnAnimation();
        }

        private void night(Canvas canvas) {
            int w = getWidth(), h = getHeight();
            if (w == 0 || h == 0) return;
            if (!placed) {
                placed = true;
                long seed = 20261225L;
                for (int i = 0; i < FLAKES; i++) {
                    seed = seed * 6364136223846793005L + 1442695040888963407L;
                    x[i] = ((seed >>> 33) % 10000) / 10000f;
                    seed = seed * 6364136223846793005L + 1442695040888963407L;
                    y[i] = ((seed >>> 33) % 10000) / 10000f;
                    seed = seed * 6364136223846793005L + 1442695040888963407L;
                    float depth = ((seed >>> 33) % 1000) / 1000f;      // near flakes are larger, brighter and faster
                    size[i] = 0.9f + 2.3f * depth;
                    fall[i] = 0.035f + 0.075f * depth;
                    sway[i] = i * 2.399f;
                }
                for (int i = 0; i < STARS; i++) {
                    seed = seed * 6364136223846793005L + 1442695040888963407L;
                    starX[i] = ((seed >>> 33) % 10000) / 10000f;
                    seed = seed * 6364136223846793005L + 1442695040888963407L;
                    starY[i] = ((seed >>> 33) % 10000) / 10000f;
                    seed = seed * 6364136223846793005L + 1442695040888963407L;
                    starSize[i] = 0.7f + 1.3f * ((seed >>> 33) % 1000) / 1000f;
                }
            }
            long now = SystemClock.uptimeMillis();
            float dt = last == 0 ? 0.016f : Math.min(0.1f, (now - last) / 1000f);
            last = now;
            float lift = c.reactive ? Math.max(0, Math.min(1, c.level)) : 0;
            int star = darkNow ? second : soft;
            for (int i = 0; i < STARS; i++) {
                float twinkle = (float) (0.5 + 0.5 * Math.sin(now / (900.0 + i * 37) + i * 1.9));
                paint.setColor(alpha(star, (darkNow ? 0.10f : 0.08f) + 0.34f * twinkle + 0.10f * lift));
                canvas.drawCircle(starX[i] * w, starY[i] * h, ksTheme.px(starSize[i]), paint);
            }
            if (!c.festive) return;
            int flake = darkNow ? 0xFFFFFFFF : 0xFFB7A3B0;
            for (int i = 0; i < FLAKES; i++) {
                y[i] += fall[i] * dt;
                if (y[i] > 1.03f) y[i] -= 1.06f;
                float drift = (float) Math.sin(now / 2300.0 + sway[i]) * 0.012f;
                float depth = (size[i] - 0.9f) / 2.3f;
                paint.setColor(alpha(flake, 0.16f + 0.42f * depth + 0.15f * lift));
                canvas.drawCircle((x[i] + drift) * w, y[i] * h, ksTheme.px(size[i]), paint);
            }
        }
    }
}
