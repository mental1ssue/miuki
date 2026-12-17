package miuki.su.module.blatant;

import miuki.su.MiukiClient;
import miuki.su.config.ClientSettings;
import miuki.su.event.EventHandler;
import miuki.su.event.impl.EventPrePlayerTick;
import miuki.su.input.KeyBindingHelper;
import miuki.su.module.Category;
import miuki.su.module.Mod;
import miuki.su.module.combat.AimAssist;
import miuki.su.utils.RotationUtil;
import miuki.su.value.NumberValue;
import miuki.su.wrapper.impl.EntityLivingBase;
import miuki.su.wrapper.impl.EntityPlayerSP;
import miuki.su.wrapper.impl.GameSettings;
import miuki.su.wrapper.impl.KeyBinding;
import miuki.su.wrapper.impl.Minecraft;

public class Strafe
extends Mod {
    private final NumberValue selfMinAngle;
    private boolean sprintReset;
    private final NumberValue distance = NumberValue.create((Object)this, "Distance", "#.#", "", 0.1, 3.3, 6.0, 0.1);
    private AimAssist aimAssist;
    private final NumberValue targetMinAngle;
    private final NumberValue speed = NumberValue.create(this, "Speed", "#.#", "", 0.1, 0.5, 1.0);

    public Strafe() {
        super("Strafe", -256, Category.OTHER);
        this.targetMinAngle = NumberValue.create(this, "Target minimum angle", "#", "", 1.0, 120.0, 360.0);
        this.selfMinAngle = NumberValue.create(this, "Your minimum angle", "#", "", 1.0, 90.0, 360.0);
        this.addValue(this.distance, this.speed, this.targetMinAngle, this.selfMinAngle);
        this.v(10L, true);
    }

    private void initAimAssist() {
        this.aimAssist = MiukiClient.INSTANCE.getModManager().getMod(AimAssist.class);
    }

    private void applyStrafe() {
        double targetDistance;
        if (Minecraft.a_pt_1_w().isNotNull()) {
            return;
        }
        EntityPlayerSP player = Minecraft.a_xH_J();
        GameSettings settings = Minecraft.a_w3_0_S();
        KeyBinding sprintKey = settings.s();
        boolean physicallyDown = ClientSettings.isPhysicalKeyDown(sprintKey);
        KeyBindingHelper.setPressedAndTick(Minecraft.a_w3_0_S().s(), physicallyDown);
        double distanceValue = (Double)this.distance.java_lang_Object_K();
        double speedValue = (Double)this.speed.java_lang_Object_K() / 5.0;
        speedValue *= 0.1;
        boolean hasTarget = this.aimAssist.boolean_r() && this.aimAssist.getCurrentTarget() != null;
        EntityLivingBase target = new EntityLivingBase(this.aimAssist.getCurrentTarget());
        if (target.isNull()) {
            return;
        }
        boolean targetAngle = RotationUtil.g(player, target, (Double)this.targetMinAngle.java_lang_Object_K() / 2.0);
        boolean selfAngle = RotationUtil.g(target, player, (Double)this.selfMinAngle.java_lang_Object_K() / 2.0);
        if (hasTarget && targetAngle && selfAngle && (targetDistance = (double)player.getDistanceToEntity(target)) < distanceValue && !player.boolean_h() && !player.boolean_r() && !player.boolean_S() && player.boolean_b() && !player.boolean_o()) {
            double targetX = target.double_z();
            double targetZ = target.double_h();
            if (player.double_z() - targetX > 0.5) {
                player.r(player.double_t() + speedValue);
            }
            if (player.double_z() - targetX < 0.5) {
                player.r(player.double_t() - speedValue);
            }
            if (player.double_h() - targetZ > 0.5) {
                player.i(player.double_T() + speedValue);
            }
            if (player.double_h() - targetZ < 0.5) {
                player.i(player.double_T() - speedValue);
            }
            this.sprintReset = true;
        }
    }

    @EventHandler
    public void onTick(EventPrePlayerTick event) {
        EntityPlayerSP player = Minecraft.a_xH_J();
        if (this.sprintReset) {
            player.R(false);
            this.sprintReset = false;
        }
    }

    @Override
    public void onFinishModuleInitialization() {
        this.initAimAssist();
    }

    @Override
    public void onScheduledAction() {
        this.applyStrafe();
    }
}

