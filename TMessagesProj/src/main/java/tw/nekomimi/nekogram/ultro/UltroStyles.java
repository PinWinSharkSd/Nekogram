package tw.nekomimi.nekogram.ultro;

/**
 * MOD BY @ULTRO_N - the style catalogue.
 *
 * Each style carries everything a message look needs: the incoming and outgoing bubble colour, the
 * text colour on each, the chat background, the corner geometry, the tail, a border, a shadow, a
 * gradient and an inset.
 *
 * The geometry is what makes the styles tell each other apart, not the colour. A style says:
 *   - radiusDp      the main corner radius
 *   - radius2Dp     the secondary radius used by cornerMode
 *   - cornerMode    0 all corners equal, 1 the tail corner is small, 2 the bottom corners are
 *                   small, 3 the top corners are small, 4 the corner opposite the tail is small
 *   - pill          true means a full pill: the radius is half the bubble height
 *   - tailSizeDp    the tail length; 0 with TAIL_NONE means no tail
 *   - insetDp       how much smaller the bubble is than the space it is given
 *
 * Style 0 is the app's own theme: it draws nothing itself, so Telegram paints the message exactly
 * as the chosen theme says. That is the way back to the original look.
 */
public final class UltroStyles {

    public static final int TAIL_NONE = 0;
    public static final int TAIL_SMALL = 1;

    public static final int CORNERS_EQUAL = 0;
    public static final int CORNERS_TAIL_SMALL = 1;
    public static final int CORNERS_BOTTOM_SMALL = 2;
    public static final int CORNERS_TOP_SMALL = 3;
    public static final int CORNERS_OPPOSITE_SMALL = 4;

    public static final class Style {
        public final String name;
        public final String shortName;
        public final String description;
        public final int background;
        public final int backgroundEnd;
        public final int inColor;
        public final int outColor;
        public final int inText;
        public final int outText;
        public final float radiusDp;
        public final float radius2Dp;
        public final int cornerMode;
        public final boolean pill;
        public final int tail;
        public final float tailSizeDp;
        public final float borderDp;
        public final int borderColor;
        public final boolean shadow;
        public final int gradient;
        public final float insetDp;
        public final boolean noBubble;
        public final boolean followTheme;

        Style(String name, String shortName, String description,
              int background, int backgroundEnd, int inColor, int outColor, int inText, int outText,
              float radiusDp, float radius2Dp, int cornerMode, boolean pill,
              int tail, float tailSizeDp, float borderDp, int borderColor,
              boolean shadow, int gradient, float insetDp, boolean noBubble, boolean followTheme) {
            this.followTheme = followTheme;
            this.name = name;
            this.shortName = shortName;
            this.description = description;
            this.background = background;
            this.backgroundEnd = backgroundEnd;
            this.inColor = inColor;
            this.outColor = outColor;
            this.inText = inText;
            this.outText = outText;
            this.radiusDp = radiusDp;
            this.radius2Dp = radius2Dp;
            this.cornerMode = cornerMode;
            this.pill = pill;
            this.tail = tail;
            this.tailSizeDp = tailSizeDp;
            this.borderDp = borderDp;
            this.borderColor = borderColor;
            this.shadow = shadow;
            this.gradient = gradient;
            this.insetDp = insetDp;
            this.noBubble = noBubble;
        }
    }

    private static final Style[] STYLES = {
            // ---- 0: the app's own theme, drawn by Telegram itself ----
            new Style("الأصلي — ثيم تليجرام", "الأصلي", "زي تليجرام بالظبط: الفقاعات و الخلفية من الثيم اللي مختاره في التطبيق",
                    0, 0, 0, 0, 0, 0,
                    0, 0, CORNERS_EQUAL, false, TAIL_NONE, 0, 0, 0, false, 0, 0, false, true),

            // ---- copies of real apps, each with its own silhouette ----
            new Style("تيليجرام فاتح", "تيليجرام", "خلفية فاتحة، صادرة خضراء فاتحة، فقاعة كاملة الاستدارة بدون ذيل",
                    0xffeef2f7, 0xffe2e9f2, 0xffffffff, 0xffeeffde, 0xff000000, 0xff000000,
                    0, 0, CORNERS_EQUAL, true, TAIL_NONE, 0, 0, 0, false, 0, 0, false, false),

            new Style("تيليجرام غامق", "تيليجرام غامق", "خلفية 0F0F0F، صادرة 2B5278، زوايا علوية ٢٠ و سفلية ٦",
                    0xff0f0f0f, 0xff161616, 0xff212121, 0xff2b5278, 0xffffffff, 0xffffffff,
                    20, 6, CORNERS_BOTTOM_SMALL, false, TAIL_NONE, 0, 0, 0, false, 0, 0, false, false),

            new Style("واتساب", "واتساب", "خلفية EFEАE2، صادرة D9FDD3، زوايا ١٢ و ركن الذيل ٣ و ذيل صغير",
                    0xffefeae2, 0xffe8e2d8, 0xffffffff, 0xffd9fdd3, 0xff111b21, 0xff111b21,
                    12, 3, CORNERS_TAIL_SMALL, false, TAIL_SMALL, 7, 0, 0, false, 0, 0, false, false),

            new Style("واتساب غامق", "واتساب غامق", "خلفية 0B141A، صادرة 005C4B، زوايا ٩ و ذيل طويل",
                    0xff0b141a, 0xff101c24, 0xff202c33, 0xff005c4b, 0xffe9edef, 0xffe9edef,
                    9, 2, CORNERS_TAIL_SMALL, false, TAIL_SMALL, 11, 0, 0, false, 0, 0, false, false),

            new Style("آي مسج", "آي مسج", "خلفية بيضاء، صادرة 0B93F6، فقاعة كاملة مع فراغ ٢ حولها",
                    0xffffffff, 0xfff7f7fa, 0xffe5e5ea, 0xff0b93f6, 0xff000000, 0xffffffff,
                    0, 0, CORNERS_EQUAL, true, TAIL_NONE, 0, 0, 0, false, 0, 2, false, false),

            new Style("آي مسج غامق", "آي مسج غامق", "خلفية سوداء، صادرة 2652D9، فقاعة أصغر بفراغ ٥",
                    0xff000000, 0xff0d0d10, 0xff26252a, 0xff2652d9, 0xffffffff, 0xffffffff,
                    0, 0, CORNERS_EQUAL, true, TAIL_NONE, 0, 0, 0, false, 0, 5, false, false),

            new Style("سيغنال", "سيغنال", "خلفية F9FAFD، صادرة 426CF6، زوايا ١٨ و ذيل قصير ٥ و فراغ ١",
                    0xfff9fafd, 0xffeef1f8, 0xffdedfe7, 0xff426cf6, 0xff1b1c1e, 0xffffffff,
                    18, 18, CORNERS_EQUAL, false, TAIL_SMALL, 5, 0, 0, false, 0, 1, false, false),

            new Style("إنستجرام DM", "إنستجرام", "صادرة بتدرّج A033FF إلى E24AA2، فقاعة كاملة بفراغ ١ و ذيل ٦",
                    0xffffffff, 0xfffaf7ff, 0xffefefef, 0xffa033ff, 0xff000000, 0xffffffff,
                    0, 0, CORNERS_EQUAL, true, TAIL_SMALL, 6, 0, 0, false, 1, 1, false, false),

            new Style("ديسكورد", "ديسكورد", "بدون فقاعة أصلًا: النص على خلفية 313338",
                    0xff313338, 0xff2b2d31, 0x00000000, 0x00000000, 0xffdbdee1, 0xffdbdee1,
                    0, 0, CORNERS_EQUAL, false, TAIL_NONE, 0, 0, 0, false, 0, 0, true, false),

            // ---- deliberate designs ----
            new Style("دارك نضيف", "دارك نضيف", "خلفية 0E1116، صادرة 2563EB، زوايا علوية ٤ و سفلية ١٦ و ذيل صغير",
                    0xff0e1116, 0xff141a21, 0xff1a1f26, 0xff2563eb, 0xffe6edf3, 0xffffffff,
                    16, 4, CORNERS_TOP_SMALL, false, TAIL_SMALL, 6, 0, 0, false, 0, 0, false, false),

            new Style("نيون", "نيون", "خلفية سوداء، صادرة سماوي، زوايا ١٤ بحد وردي و فراغ ٢",
                    0xff06060c, 0xff0d0a18, 0xff14141f, 0xff00e5ff, 0xffe8f9ff, 0xff001014,
                    14, 14, CORNERS_EQUAL, false, TAIL_NONE, 0, 1.5f, 0xffff2d95, false, 0, 2, false, false),

            new Style("ورق", "ورق", "خلفية F3ECDC، فقاعات كريمية و حد بني رفيع و ظل",
                    0xfff3ecdc, 0xffe9dfc9, 0xfffffdf7, 0xfffff0ce, 0xff4a3f2a, 0xff4a3f2a,
                    4, 4, CORNERS_EQUAL, false, TAIL_NONE, 0, 1, 0xffd9cfb8, true, 0, 0, false, false),

            new Style("تيرمينال", "تيرمينال", "خلفية سوداء مخضرّة، زوايا صفر و حد أخضر",
                    0xff0a0f0a, 0xff0d140d, 0xff0f1a0f, 0xff10240f, 0xffb8ffc2, 0xffb8ffc2,
                    0, 0, CORNERS_EQUAL, false, TAIL_NONE, 0, 1, 0xff2bff88, false, 0, 0, false, false),

            new Style("مطفي", "مطفي", "ألوان هادئة مسطّحة، زوايا ١٢ و الركن المقابل للذيل ٣",
                    0xff14161a, 0xff191c21, 0xff1f2329, 0xff2a2f36, 0xffc9d1d9, 0xffe6edf3,
                    12, 3, CORNERS_OPPOSITE_SMALL, false, TAIL_NONE, 0, 0, 0, false, 0, 0, false, false),

            new Style("بسيط جدًا", "بسيط", "خلفية فاتحة، زوايا ٨، حد رفيع و فراغ ١",
                    0xfff7f7f9, 0xffeef0f3, 0xffffffff, 0xffe8eef5, 0xff22262b, 0xff22262b,
                    8, 8, CORNERS_EQUAL, false, TAIL_NONE, 0, 1, 0xffe3e5e8, false, 0, 1, false, false)
    };

    private UltroStyles() {
    }

    /** The app theme's own colours as a drawable style, read at call time. */
    public static Style fromTheme(int inColor, int outColor, int inText, int outText) {
        return new Style("الأصلي — ثيم تليجرام", "الأصلي", "ألوان الثيم المختار في التطبيق نفسه",
                0, 0, inColor, outColor, inText, outText,
                0, 0, CORNERS_EQUAL, true, TAIL_NONE, 0, 0, 0, false, 0, 0, false, false);
    }

    public static int count() {
        return STYLES.length;
    }

    public static Style get(int index) {
        if (index < 0 || index >= STYLES.length) {
            index = 0;
        }
        return STYLES[index];
    }

    public static String name(int index) {
        return get(index).name;
    }

    public static String shortName(int index) {
        return get(index).shortName;
    }

    public static String description(int index) {
        return get(index).description;
    }
}
