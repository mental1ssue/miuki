package miuki.module;

import miuki.setting.Setting;
import miuki.ui.Gfx;
import miuki.ui.Theme;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.StringUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/** Nametags: a readable label (name, health, distance) above every target, drawn in screen space. */
public final class NametagsModule extends TargetModule {
    private static final String[] NAME_COLORS = {"White", "Theme", "Health"};

    public final Setting.Mode nameColor = add(new Setting.Mode("Name color", 0, NAME_COLORS));
    public final Setting.Bool showHealth = add(new Setting.Bool("Health", true));
    public final Setting.Bool showDistance = add(new Setting.Bool("Distance", true));
    public final Setting.Bool healthBar = add(new Setting.Bool("Health bar", true));
    public final Setting.Bool background = add(new Setting.Bool("Background", true));
    public final Setting.Num scale = add(new Setting.Num("Scale", 1.0, 0.5, 2.0, 0.1, "x"));
    public final Setting.Num height = add(new Setting.Num("Height offset", 0.35, 0.0, 1.5, 0.05, "m"));

    private final List<Tag> tags = new ArrayList<Tag>();
    private final double[] rel = new double[3];
    private final float[] scr = new float[3];

    private static final Comparator<Tag> FAR_FIRST = new Comparator<Tag>() {
        @Override
        public int compare(Tag a, Tag b) {
            return Double.compare(b.dist, a.dist);
        }
    };

    private static final class Tag {
        final EntityLivingBase e;
        final double dist;
        final float x;
        final float y;

        Tag(EntityLivingBase e, double dist, float x, float y) {
            this.e = e;
            this.dist = dist;
            this.x = x;
            this.y = y;
        }
    }

    public NametagsModule() {
        super("Nametags", "Name, health and distance above entities", false);
    }

    @Override
    @SuppressWarnings("unchecked")
    public void onRender2D() {
        Minecraft mc = Minecraft.getMinecraft();
        if (!Projection.valid || mc.theWorld == null || mc.thePlayer == null) {
            return;
        }
        float pt = Projection.partial;
        Entity view = mc.getRenderViewEntity() == null ? mc.thePlayer : mc.getRenderViewEntity();
        List<Entity> all = mc.theWorld.loadedEntityList;
        tags.clear();
        for (int i = 0; i < all.size(); i++) {
            Entity e = all.get(i);
            if (e == null || e == view || e == mc.thePlayer || !accepts(e)) {
                continue;
            }
            Projection.relative(e, pt, rel);
            double dist = Math.sqrt(rel[0] * rel[0] + rel[1] * rel[1] + rel[2] * rel[2]);
            if (dist > range.value) {
                continue;
            }
            Projection.project(rel[0], rel[1] + e.height + height.value, rel[2], scr);
            if (scr[2] < 0.5f || scr[0] < -80f || scr[0] > Projection.width + 80f
                    || scr[1] < -40f || scr[1] > Projection.height + 40f) {
                continue;
            }
            tags.add(new Tag((EntityLivingBase) e, dist, scr[0], scr[1]));
        }
        if (tags.isEmpty()) {
            return;
        }
        Collections.sort(tags, FAR_FIRST); // nearest drawn last, so it ends up on top
        Gfx.fade = 1f;
        Gfx.begin2D();
        for (int i = 0; i < tags.size(); i++) {
            draw(tags.get(i));
        }
        Gfx.end2D();
    }

    private void draw(Tag t) {
        EntityLivingBase e = t.e;
        float size = 10f * scale.get();
        float pad = 3.5f * scale.get();
        float hp = health01(e);
        int hpColor = java.awt.Color.HSBtoRGB(hp * 0.34f, 0.85f, 1f) & 0xFFFFFF;

        String name = StringUtils.stripControlCodes(e.getDisplayName().getUnformattedText());
        String hpText = showHealth.value ? " " + (int) Math.ceil(e.getHealth() + e.getAbsorptionAmount()) : "";
        String distText = showDistance.value ? " " + (int) Math.round(t.dist) + "m" : "";

        float wName = Gfx.width(name, size, 1);
        float wHp = Gfx.width(hpText, size, 1);
        float wDist = Gfx.width(distText, size * 0.85f, 0);
        float w = wName + wHp + wDist;
        float h = size;
        float boxW = w + pad * 2f;
        float boxH = h + pad * 2f - 1f;
        float x = t.x - boxW / 2f;
        float y = t.y - boxH;

        float fadeAlpha = (float) Math.max(0.35, 1.0 - Math.pow(t.dist / range.value, 3.0) * 0.65);
        if (background.value) {
            Gfx.roundRect(x, y, boxW, boxH, 3f, Theme.argb(0x000000, 0.55f * fadeAlpha));
        }
        if (healthBar.value) {
            float bw = boxW - 2f;
            Gfx.rect(x + 1f, y + boxH - 1.5f, bw, 1.5f, Theme.argb(0x000000, 0.6f * fadeAlpha));
            Gfx.rect(x + 1f, y + boxH - 1.5f, bw * hp, 1.5f, Theme.argb(hpColor, fadeAlpha));
        }
        int nameRgb;
        switch (nameColor.index) {
            case 1:
                nameRgb = Theme.accent();
                break;
            case 2:
                nameRgb = hpColor;
                break;
            default:
                nameRgb = 0xFFFFFF;
                break;
        }
        float tx = x + pad;
        float ty = y + pad - 0.5f;
        Gfx.text(name, tx, ty, size, Theme.argb(nameRgb, fadeAlpha), 1);
        tx += wName;
        if (!hpText.isEmpty()) {
            Gfx.text(hpText, tx, ty, size, Theme.argb(hpColor, fadeAlpha), 1);
            tx += wHp;
        }
        if (!distText.isEmpty()) {
            Gfx.text(distText, tx, ty + size * 0.1f, size * 0.85f, Theme.argb(Theme.TEXT_DIM, fadeAlpha), 0);
        }
    }
}
