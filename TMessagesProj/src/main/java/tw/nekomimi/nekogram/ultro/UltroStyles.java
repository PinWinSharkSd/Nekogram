package tw.nekomimi.nekogram.ultro;

/**
 * MOD BY @ULTRO_N - the style catalogue.
 *
 * Each style carries everything a message look needs: the incoming and outgoing bubble colour, the
 * text colour on each, the chat background, the corner radius or a full pill, the tail, a border, a
 * shadow, a gradient and an inset. The first seven copy a real app; the rest are deliberate designs.
 *
 * The colour values for the copies come from a published UI reference of the real clients
 * (chatmock.net/blog/messaging-app-ui-colour-reference) and, for Signal, from a design-token
 * extraction of the Signal Android build.
 */
public final class UltroStyles {

    public static final int TAIL_NONE = 0;
    public static final int TAIL_SMALL = 1;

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
        public final boolean pill;
        public final int tail;
        public final float borderDp;
        public final int borderColor;
        public final boolean shadow;
        public final int gradient;
        public final float insetDp;
        public final boolean noBubble;
        public final boolean followTheme;

        Style(String name, String shortName, String description,
              int background, int backgroundEnd, int inColor, int outColor, int inText, int outText,
              float radiusDp, boolean pill, int tail, float borderDp, int borderColor,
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
            this.pill = pill;
            this.tail = tail;
            this.borderDp = borderDp;
            this.borderColor = borderColor;
            this.shadow = shadow;
            this.gradient = gradient;
            this.insetDp = insetDp;
            this.noBubble = noBubble;
        }

    }

    private static final Style[] STYLES = {
            // ---- the app's own theme ----
            new Style("ثيم التطبيق", "ثيم التطبيق", "ألوان و خلفية الثيم المختار في التطبيق نفسه",
                    0, 0, 0, 0, 0, 0, 0, false, TAIL_NONE, 0, 0, false, 0, 0, false, true),
            // ---- copies of real apps ----
            new Style("تيليجرام فاتح", "تيليجرام", "خلفية فاتحة، صادرة أخضر فاتح، واردة بيضاء، زوايا كاملة بدون ذيل",
                    0xffeef2f7, 0xffe2e9f2, 0xffffffff, 0xffeeffde, 0xff000000, 0xff000000,
                    0, true, TAIL_NONE, 0, 0, false, 0, 0, false, false),
            new Style("تيليجرام غامق", "تيليجرام غامق", "صادرة أزرق فولاذي 2B5278، واردة 212121 على خلفية 0F0F0F",
                    0xff0f0f0f, 0xff161616, 0xff212121, 0xff2b5278, 0xffffffff, 0xffffffff,
                    0, true, TAIL_NONE, 0, 0, false, 0, 0, false, false),
            new Style("واتساب", "واتساب", "خلفية EFEАE2، صادرة D9FDD3، واردة بيضاء، زوايا ١٢ و ذيل",
                    0xffefeae2, 0xffe8e2d8, 0xffffffff, 0xffd9fdd3, 0xff111b21, 0xff111b21,
                    12, false, TAIL_SMALL, 0, 0, false, 0, 0, false, false),
            new Style("واتساب غامق", "واتساب غامق", "خلفية 0B141A، صادرة 005C4B، واردة 202C33",
                    0xff0b141a, 0xff101c24, 0xff202c33, 0xff005c4b, 0xffe9edef, 0xffe9edef,
                    12, false, TAIL_SMALL, 0, 0, false, 0, 0, false, false),
            new Style("آي مسج", "آي مسج", "خلفية بيضاء، صادرة 0B93F6، واردة E5E5EA، زوايا كاملة",
                    0xffffffff, 0xfff7f7fa, 0xffe5e5ea, 0xff0b93f6, 0xff000000, 0xffffffff,
                    0, true, TAIL_NONE, 0, 0, false, 0, 0, false, false),
            new Style("آي مسج غامق", "آي مسج غامق", "خلفية سوداء، صادرة 2652D9، واردة 26252A",
                    0xff000000, 0xff0d0d10, 0xff26252a, 0xff2652d9, 0xffffffff, 0xffffffff,
                    0, true, TAIL_NONE, 0, 0, false, 0, 0, false, false),
            new Style("سيغنال", "سيغنال", "خلفية F9FAFD، صادرة 426CF6، واردة DEDFE7، زوايا ١٨",
                    0xfff9fafd, 0xffeef1f8, 0xffdedfe7, 0xff426cf6, 0xff1b1c1e, 0xffffffff,
                    18, false, TAIL_NONE, 0, 0, false, 0, 0, false, false),
            new Style("إنستجرام DM", "إنستجرام", "خلفية بيضاء، صادرة بتدرّج A033FF إلى E24AA2، واردة EFEFEF",
                    0xffffffff, 0xfffaf7ff, 0xffefefef, 0xffa033ff, 0xff000000, 0xffffffff,
                    0, true, TAIL_NONE, 0, 0, false, 1, 0, false, false),
            new Style("ديسكورد", "ديسكورد", "بدون فقاعة أصلًا: النص على خلفية 313338",
                    0xff313338, 0xff2b2d31, 0x00000000, 0x00000000, 0xffdbdee1, 0xffdbdee1,
                    0, false, TAIL_NONE, 0, 0, false, 0, 0, true, false),
            // ---- deliberate designs ----
            new Style("دارك نضيف", "دارك نضيف", "خلفية 0E1116، صادرة 2563EB، واردة 1A1F26، زوايا ١٦",
                    0xff0e1116, 0xff141a21, 0xff1a1f26, 0xff2563eb, 0xffe6edf3, 0xffffffff,
                    16, false, TAIL_NONE, 0, 0, false, 0, 0, false, false),
            new Style("نيون", "نيون", "خلفية سوداء، صادرة سماوي مضيء، واردة بحد وردي",
                    0xff06060c, 0xff0d0a18, 0xff14141f, 0xff00e5ff, 0xffe8f9ff, 0xff001014,
                    14, false, TAIL_NONE, 1.5f, 0xffff2d95, false, 0, 0, false, false),
            new Style("ورق", "ورق", "خلفية F3ECDC، فقاعات كريمية و حد بني رفيع و ظل",
                    0xfff3ecdc, 0xffe9dfc9, 0xfffffdf7, 0xfffff0ce, 0xff4a3f2a, 0xff4a3f2a,
                    4, false, TAIL_NONE, 1, 0xffd9cfb8, true, 0, 0, false, false),
            new Style("تيرمينال", "تيرمينال", "خلفية سوداء مخضرّة، حدود خضراء، زوايا صفر",
                    0xff0a0f0a, 0xff0d140d, 0xff0f1a0f, 0xff10240f, 0xffb8ffc2, 0xffb8ffc2,
                    0, false, TAIL_NONE, 1, 0xff2bff88, false, 0, 0, false, false),
            new Style("مطفي", "مطفي", "بدون ظل و لا تدرّج: ألوان هادئة مسطّحة",
                    0xff14161a, 0xff191c21, 0xff1f2329, 0xff2a2f36, 0xffc9d1d9, 0xffe6edf3,
                    12, false, TAIL_NONE, 0, 0, false, 0, 0, false, false),
            new Style("بسيط جدًا", "بسيط", "خلفية فاتحة، فقاعات رمادية و حد رفيع، زوايا ٨",
                    0xfff7f7f9, 0xffeef0f3, 0xffffffff, 0xffe8eef5, 0xff22262b, 0xff22262b,
                    8, false, TAIL_NONE, 1, 0xffe3e5e8, false, 0, 0, false, false)
    };

    private UltroStyles() {
    }

    /** The app theme's own colours as a drawable style, read at call time. */
    public static Style fromTheme(int inColor, int outColor, int inText, int outText) {
        return new Style("ثيم التطبيق", "ثيم التطبيق", "ألوان الثيم المختار في التطبيق نفسه",
                0, 0, inColor, outColor, inText, outText, 0, true, TAIL_NONE, 0, 0, false, 0, 0, false, false);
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
