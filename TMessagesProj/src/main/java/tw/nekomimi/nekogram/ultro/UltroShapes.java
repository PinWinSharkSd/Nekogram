package tw.nekomimi.nekogram.ultro;

/**
 * MOD BY @ULTRO_N - the bubble shape catalogue.
 *
 * Every entry is a real set of drawing values: corner radius or a full pill, a tail style, a border
 * weight, a shadow, a gradient, a fill and an inset. Nothing here depends on the Android version.
 */
public final class UltroShapes {

    public static final int TAIL_NONE = 0;
    public static final int TAIL_SMALL = 1;
    public static final int TAIL_BIG = 2;
    public static final int TAIL_TOP = 3;

    public static final class Def {
        public final String name;
        public final String shortName;
        public final String description;
        public final float radiusDp;
        public final boolean pill;
        public final int tail;
        public final float borderDp;
        public final boolean shadow;
        public final float insetDp;
        public final int gradient;
        public final boolean faint;
        public final boolean darker;
        public final boolean lighter;

        Def(String name, String shortName, String description, float radiusDp, boolean pill, int tail, float borderDp,
            boolean shadow, float insetDp, int gradient, boolean faint, boolean darker, boolean lighter) {
            this.name = name;
            this.shortName = shortName;
            this.description = description;
            this.radiusDp = radiusDp;
            this.pill = pill;
            this.tail = tail;
            this.borderDp = borderDp;
            this.shadow = shadow;
            this.insetDp = insetDp;
            this.gradient = gradient;
            this.faint = faint;
            this.darker = darker;
            this.lighter = lighter;
        }
    }

    private static final Def[] SHAPES = {
            new Def("تيليجرام الكلاسيكي", "كلاسيكي", "شكل تيليجرام الأصلي بذيل", 0, false, TAIL_NONE, 0, false, 0, 0, false, false, false),
            new Def("بدون ذيل", "بدون ذيل", "زوايا كبيرة و من غير ذيل", 20, false, TAIL_NONE, 0, true, 0, 0, false, false, false),
            new Def("مربّع", "مربّع", "زوايا ٢dp حادّة", 2, false, TAIL_NONE, 0, false, 0, 0, false, false, false),
            new Def("آي مسج", "آي مسج", "زوايا ١٤dp، فقاعة أعرض و أفتح", 14, false, TAIL_NONE, 0, false, -10, 0, false, false, true),
            new Def("واتساب", "واتساب", "زوايا ٨dp و ذيل صغير", 8, false, TAIL_SMALL, 0, false, 0, 0, false, false, false),
            new Def("حبّة", "حبّة", "الفقاعة بيضاوية بالكامل", 0, true, TAIL_NONE, 0, false, 0, 0, false, false, false),
            new Def("بحدود", "بحدود", "تعبئة خفيفة جدًا و حد قوي", 18, false, TAIL_NONE, 2, false, 0, 0, true, false, false),
            new Def("مضغوط", "مضغوط", "فقاعة أصغر جوه نفس المساحة", 10, false, TAIL_NONE, 0, false, 6, 0, false, false, false),
            new Def("ذيل كبير", "ذيل كبير", "زوايا ١٦dp و ذيل واضح", 16, false, TAIL_BIG, 0, false, 0, 0, false, false, false),
            new Def("ذيل فوق", "ذيل فوق", "الذيل من فوق", 16, false, TAIL_TOP, 0, false, 0, 0, false, false, false),
            new Def("ورق", "ورق", "زوايا ٦dp و ظل ناعم", 6, false, TAIL_NONE, 0, true, 0, 1, false, false, false),
            new Def("تيرمينال", "تيرمينال", "زوايا صفر و حد سميك", 0, false, TAIL_NONE, 2.5f, false, 0, 0, false, true, false),
            new Def("فقاعة هوائية", "هوائية", "بيضاوية عريضة و ظل", 0, true, TAIL_NONE, 0, true, -6, 0, false, false, false),
            new Def("زوايا ناعمة", "ناعمة", "زوايا ٢٤dp و ظل خفيف", 24, false, TAIL_NONE, 0, true, 0, 0, false, false, false),
            new Def("حادّ غامق", "حادّ", "زوايا ٢dp و لون أغمق", 2, false, TAIL_NONE, 0, false, 0, 0, false, true, false),
            new Def("متدرّج فاتح", "متدرّج", "تدرّج من فوق لتحت", 20, false, TAIL_NONE, 0, false, 0, 1, false, false, false),
            new Def("متدرّج غامق", "غامق", "تدرّج غامق من فوق", 20, false, TAIL_NONE, 0, false, 0, -1, false, false, false),
            new Def("حد سميك", "حد سميك", "زوايا ١٦dp و حد ٢.٥dp", 16, false, TAIL_NONE, 2.5f, false, 0, 0, false, false, false),
            new Def("حد رفيع", "حد رفيع", "زوايا ١٦dp و حد ١dp", 16, false, TAIL_NONE, 1, false, 0, 0, false, false, false),
            new Def("مرفوع", "مرفوع", "ظل أقوى تحت الفقاعة", 18, false, TAIL_NONE, 0, true, 0, 0, false, false, false),
            new Def("مسطّح", "مسطّح", "لون أفتح و من غير ظل", 18, false, TAIL_NONE, 0, false, 0, 0, false, false, true),
            new Def("عريض جدًا", "عريض", "بيضاوية و أعرض من العادي", 0, true, TAIL_NONE, 0, false, -8, 0, false, false, false),
            new Def("صغير", "صغير", "فقاعة صغيرة جوه المساحة", 12, false, TAIL_NONE, 0, false, 8, 0, false, false, false),
            new Def("ذيل و حدود", "ذيل+حد", "ذيل صغير مع حد رفيع", 14, false, TAIL_SMALL, 1.5f, false, 0, 0, false, false, false)
    };

    private UltroShapes() {
    }

    public static int count() {
        return SHAPES.length;
    }

    public static Def get(int index) {
        if (index < 0 || index >= SHAPES.length) {
            index = 1;
        }
        return SHAPES[index];
    }

    public static String shortName(int index) {
        return get(index).shortName;
    }

    public static String name(int index) {
        return get(index).name;
    }

    public static String description(int index) {
        return get(index).description;
    }
}
