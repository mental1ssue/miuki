package miuki.su.manager;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import miuki.su.MiukiClient;
import miuki.su.config.Profile;
import miuki.su.event.EventHandler;
import miuki.su.event.EventListener;
import miuki.su.event.impl.EventModStateChange;
import miuki.su.module.Category;
import miuki.su.module.MinecraftVersionConstraint;
import miuki.su.module.Mod;
import miuki.su.module.SubModule;
import miuki.su.module.blatant.AutoAnchor;
import miuki.su.module.blatant.AntiBot;
import miuki.su.module.blatant.AutoHeal;
import miuki.su.module.blatant.Backtrack;
import miuki.su.module.blatant.blink.BlinkPacketRenderModule;
import miuki.su.module.blatant.BlockIn;
import miuki.su.module.blatant.Fly;
import miuki.su.module.blatant.HitBoxes;
import miuki.su.module.blatant.InvWalk;
import miuki.su.module.blatant.KeepSprint;
import miuki.su.module.blatant.KillAura;
import miuki.su.module.blatant.NoFall;
import miuki.su.module.blatant.NoSlowdown;
import miuki.su.module.blatant.SafeWalk;
import miuki.su.module.blatant.Scaffold;
import miuki.su.module.blatant.Speed;
import miuki.su.module.blatant.Timer;
import miuki.su.module.combat.AimAssist;
import miuki.su.module.combat.Triggerbot;
import miuki.su.module.combat.autoclicker.AutoClickerInputModule;
import miuki.su.module.combat.HitSwap;
import miuki.su.module.combat.BlockHit;
import miuki.su.module.combat.BowAimbot;
import miuki.su.module.combat.CrystalAura;
import miuki.su.module.combat.LeftClicker;
import miuki.su.module.combat.Reach;
import miuki.su.module.combat.RightClicker;
import miuki.su.module.combat.SilentAura;
import miuki.su.module.combat.silentaura.SilentAuraTargetingModule;
import miuki.su.module.combat.Sprint;
import miuki.su.module.combat.WTap;
import miuki.su.module.combat.Velocity;
import miuki.su.module.combat.velocity.VelocityPacketMode;
import miuki.su.module.combat.velocity.VelocityPacketReceiveMode;
import miuki.su.module.combat.HitSelect;
import miuki.su.module.combat.silentaura.SilentAuraClicker;
import miuki.su.module.render.BedPlates;
import miuki.su.module.world.MurderFinder;
import miuki.su.module.none.ClientSettings;
import miuki.su.module.none.MouseDelayFix;
import miuki.su.module.render.Search;
import miuki.su.module.none.TextGuiSettings;
import miuki.su.module.world.XRay;
import miuki.su.module.world.AntiAFK;
import miuki.su.module.render.Animations;
import miuki.su.module.render.AntiDebuff;
import miuki.su.module.render.Arrows;
import miuki.su.module.render.Chams;
import miuki.su.module.render.ESP;
import miuki.su.module.render.PropHunt;
import miuki.su.module.render.Freecam;
import miuki.su.module.render.Fullbright;
import miuki.su.module.render.Health;
import miuki.su.module.render.Indicators;
import miuki.su.module.render.ItemESP;
import miuki.su.module.render.NameTags;
import miuki.su.module.render.Explosions;
import miuki.su.module.render.SpawnerFinder;
import miuki.su.module.render.StorageESP;
import miuki.su.module.render.Tracers;
import miuki.su.module.render.Trajectories;
import miuki.su.module.render.hud.ArmorStatusHudModule;
import miuki.su.module.render.hud.BlockOverlayHudModule;
import miuki.su.module.render.hud.BlockRenderColorOverrideHudModule;
import miuki.su.module.render.hud.BlockhitAnimationHudModule;
import miuki.su.module.render.hud.ClockHudModule;
import miuki.su.module.render.hud.CompassHudModule;
import miuki.su.module.render.hud.CoordinatesHudModule;
import miuki.su.module.render.hud.FpsDisplayHudModule;
import miuki.su.module.render.hud.FreeLookHudModule;
import miuki.su.module.render.hud.HudModule;
import miuki.su.module.render.hud.InventoryBlurHudModule;
import miuki.su.module.render.hud.KeystrokesHudModule;
import miuki.su.module.render.hud.NoClickDelayHudModule;
import miuki.su.module.render.hud.NoFogHudModule;
import miuki.su.module.render.hud.NoHurtCameraHudModule;
import miuki.su.module.render.hud.NoHurtDelayHudModule;
import miuki.su.module.render.hud.PotionEffectsHudModule;
import miuki.su.module.render.hud.ReachDisplayHudModule;
import miuki.su.module.render.hud.ScoreboardHudModule;
import miuki.su.module.render.hud.TimeChangerHudModule;
import miuki.su.module.render.hud.WeatherChangerHudModule;
import miuki.su.module.render.proj.Projectiles;
import miuki.su.module.utility.ArmorSwitch;
import miuki.su.module.utility.AutoArmor;
import miuki.su.module.utility.InvCleaner;
import miuki.su.module.utility.MLG;
import miuki.su.module.utility.AutoPearl;
import miuki.su.module.utility.AutoTool;
import miuki.su.module.utility.AutoTotem;
import miuki.su.module.utility.Clutch;
import miuki.su.module.utility.InventoryManager;
import miuki.su.module.utility.AutoHotbar;
import miuki.su.module.utility.AutoFish;
import miuki.su.module.utility.Panic;
import miuki.su.module.utility.Parkour;
import miuki.su.module.utility.Refill;
import miuki.su.module.utility.ThrowDebuff;
import miuki.su.module.utility.Throwpot;
import miuki.su.module.utility.WindCharge;
import miuki.su.module.utility.inventory.InventoryActionModule;
import miuki.su.module.world.BedBreaker;
import miuki.su.module.world.ChestSteal;
import miuki.su.module.world.FastPlace;
import miuki.su.module.world.FakeLag;
import miuki.su.notification.NotificationType;
import miuki.su.notification.ReusableTextNotification;
import miuki.su.ui.click.component.GuiComponent;
import miuki.su.unmap.ModeSelection;
import miuki.su.value.ModeValue;
import miuki.su.value.SubModuleValue;
import miuki.su.value.Value;
import miuki.su.wrapper.impl.ForgeVersion;
import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.stream.Stream;
import org.jetbrains.annotations.Nullable;

public class ModManager
implements EventListener {
    private static GuiComponent[] legacyCategoryComponents;
    private Map<Class<? extends Mod>, Mod> allModulesByType;
    private ArrayList<Mod> activeModuleList;
    private HashSet<Mod> enabledModules;
    private XRay xrayModule;
    private ReusableTextNotification profileSwitchNotification;
    private Map<Class<? extends Mod>, Mod> activeModulesByType;
    private boolean suppressStateNotifications;

    public Collection<Mod> getTopLevelModules() {
        ArrayList<Mod> topLevelModules = new ArrayList<Mod>();
        for (Mod mod : this.getAllModules()) {
            if (mod instanceof SubModule) continue;
            topLevelModules.add(mod);
        }
        return topLevelModules;
    }

    public void init() {
        GuiComponent[] legacyComponentsSnapshot = Category.getLegacyComponents();
        Mod[] coreModules = new Mod[61];
        coreModules[0] = new ClientSettings();
        coreModules[1] = new LeftClicker();
        coreModules[2] = new RightClicker();
        coreModules[3] = new Velocity();
        coreModules[4] = new VelocityPacketReceiveMode();
        coreModules[5] = new VelocityPacketMode();
        coreModules[6] = new Reach();
        coreModules[7] = new Throwpot();
        coreModules[8] = new Refill();
        coreModules[9] = new Tracers();
        coreModules[10] = new NameTags();
        coreModules[11] = new Search();
        coreModules[12] = new ESP();
        coreModules[13] = new ChestSteal();
        coreModules[14] = new KeepSprint();
        coreModules[15] = new FastPlace();
        coreModules[16] = new HitBoxes();
        coreModules[17] = new SpawnerFinder();
        coreModules[18] = new StorageESP();
        coreModules[19] = new Scaffold();
        coreModules[20] = new Fullbright();
        coreModules[21] = new WTap();
        coreModules[22] = new AutoArmor();
        coreModules[23] = new InvCleaner();
        coreModules[24] = new ThrowDebuff();
        coreModules[25] = new AutoTool();
        coreModules[26] = new AimAssist();
        coreModules[27] = new Trajectories();
        coreModules[28] = new AntiDebuff();
        coreModules[29] = new SafeWalk();
        coreModules[30] = new Projectiles();
        coreModules[31] = new Fly();
        coreModules[32] = new KillAura();
        coreModules[33] = new Arrows();
        coreModules[34] = new BlinkPacketRenderModule();
        coreModules[35] = new AutoPearl();
        coreModules[36] = new Panic();
        coreModules[37] = new AntiAFK();
        coreModules[38] = new ArmorSwitch();
        coreModules[39] = new ItemESP();
        coreModules[40] = new MLG();
        coreModules[41] = new AutoHotbar();
        coreModules[42] = new AutoHeal();
        coreModules[43] = new PropHunt();
        coreModules[44] = new Parkour();
        coreModules[45] = new MurderFinder();
        coreModules[46] = new BowAimbot();
        coreModules[47] = new Indicators();
        coreModules[48] = new Sprint();
        coreModules[49] = new Health();
        coreModules[50] = new HitSelect();
        coreModules[51] = new Animations();
        SilentAura silentAura = new SilentAura();
        coreModules[52] = silentAura;
        coreModules[53] = new SilentAuraClicker(silentAura);
        coreModules[54] = new SilentAuraTargetingModule();
        coreModules[55] = new Clutch();
        coreModules[56] = new InventoryManager();
        coreModules[57] = new BlockHit();
        coreModules[58] = new Timer();
        coreModules[59] = new AutoClickerInputModule();
        coreModules[60] = new BedPlates();
        this.registerModules(Stream.of(coreModules));
        ModRegistrationBuilder.create().setModule(new Explosions()).addVersionConstraint(ForgeVersion.MC_1_16_5.b()).registerWith(this);
        Mod[] versionConstrainedModules = new Mod[2];
        versionConstrainedModules[0] = new Chams();
        XRay xRay = new XRay();
        ModManager modManager = this;
        modManager.xrayModule = xRay;
        versionConstrainedModules[1] = xRay;
        this.registerModules(Stream.of(versionConstrainedModules), ModManager::addMinecraft1165Constraint);
        GuiComponent[] preservedLegacyComponents = legacyComponentsSnapshot;
        ModRegistrationBuilder.create().setModule(new Freecam()).addVersionConstraint(ForgeVersion.MC_1_16_5.b()).addVersionConstraint(ForgeVersion.MC_1_21_11.n()).registerWith(this);
        this.registerModules(Stream.of(new InvWalk()), ModManager::addMinecraft189Constraint);
        this.registerModules(Stream.of(new Backtrack()), ModManager::addBacktrackVersionConstraints);
        this.registerModules(Stream.of(new AutoFish(), new BedBreaker(), new BlockIn(), new FakeLag()), ModManager::addMinecraft1710Constraint);
        this.registerModules(Stream.of(new BedPlates()), ModManager::addBedPlatesVersionConstraints);
        this.registerModules(Stream.of(new AntiBot()));
        this.registerModules(Stream.of(new Triggerbot(), new HitSwap(), new AutoAnchor(), new WindCharge(), new CrystalAura(), new AutoTotem()), ModManager::addMinecraft1214Constraint);
        this.registerModules(Stream.of(new NoFall(), new NoSlowdown(), new Speed(), new BlockHit(), new Timer()), ModManager::addModernMinecraftConstraint);
        this.registerTextGuiSettings();
        this.registerHudModules();
        if (preservedLegacyComponents == null) {
            GuiComponent.setLegacyComponentState(new GuiComponent[2]);
        }
    }

    public boolean getState(Class<? extends Mod> clazz) {
        for (Mod mod : this.collectMods()) {
            if (!mod.getClass().equals(clazz)) continue;
            return mod.isEnabled();
        }
        return false;
    }

    private static void addMinecraft1206Constraint(ModRegistrationBuilder modRegistrationBuilder) {
        modRegistrationBuilder.addVersionConstraint(ForgeVersion.MC_1_20_6.b());
    }

    public JsonObject getEnabledNonHudModuleStates() {
        JsonObject enabledStates = new JsonObject();
        for (Mod mod : this.getAllModules()) {
            if (mod instanceof HudModule || !mod.isEnabled()) continue;
            enabledStates.addProperty(mod.getName(), Boolean.valueOf(mod.isEnabled()));
        }
        return enabledStates;
    }

    public void applyProfileModuleStates(Profile profile) {
        this.suppressStateNotifications = true;
        JsonObject enabledStates = profile.getEnabledModuleStates();
        int enabledCount = 0;
        for (Mod mod : this.collectMods()) {
            if (mod instanceof HudModule || mod.getCategory().equals(Category.NONE)) continue;
            try {
                if (enabledStates.has(mod.getName())) {
                    if (!mod.isVisible()) continue;
                    try {
                        if (mod.isEnabled()) continue;
                        mod.setEnabled(enabledStates.get(mod.getName()).getAsBoolean());
                        ++enabledCount;
                    }
                    catch (Exception exception) {
                        MiukiClient.logThrowable(exception);
                    }
                    continue;
                }
                if (mod instanceof ClientSettings || mod.getGuiColor() == 0 || !mod.isEnabled()) continue;
                mod.toggle();
            }
            catch (Exception exception) {
                MiukiClient.logThrowable(exception);
            }
        }
        this.suppressStateNotifications = false;
        if (MiukiClient.INSTANCE.getPublicProfileSettings().profileSwitchNotifications.getEffectiveValue().booleanValue()) {
            this.profileSwitchNotification.withTitle("Profile swap to " + miuki.su.config.ClientSettings.FORMAT_CODE + "6" + profile.getName())
                    .withMessage(enabledCount + " modules enabled").reset();
            MiukiClient.INSTANCE.getNotificationManager().show(this.profileSwitchNotification);
        }
    }

    private static void addModernMinecraftConstraint(ModRegistrationBuilder modRegistrationBuilder) {
        modRegistrationBuilder.addVersionConstraint(ForgeVersion.MC_1_21_4.b());
    }

    public void initializeAllModules() {
        for (Mod mod : this.allModulesByType.values()) {
            mod.I();
        }
    }

    private void registerModules(Stream<Mod> modules, Consumer<ModRegistrationBuilder<?>> customizer) {
        modules.forEach(module -> this.registerModuleWithCustomizer(customizer, module));
    }

    public HashSet<Mod> getMods() {
        return this.enabledModules;
    }

    public static void setLegacyCategoryComponents(GuiComponent[] components) {
        legacyCategoryComponents = components;
    }

    private void registerModules(Stream<Mod> modules) {
        this.registerModules(modules, ModManager::noAdditionalConstraints);
    }

    void registerModule(Mod module, List<List<MinecraftVersionConstraint>> constraintGroups, boolean enableImmediately) {
        this.allModulesByType.put(module.getClass(), module);
        if (!constraintGroups.isEmpty()) {
            boolean supported = false;
            for (List<MinecraftVersionConstraint> constraints : constraintGroups) {
                List<MinecraftVersionConstraint> activeConstraints = MinecraftVersionConstraint.o(constraints);
                if (!activeConstraints.isEmpty()) continue;
                supported = true;
            }
            if (!supported) {
                return;
            }
        }
        this.activeModulesByType.put(module.getClass(), module);
        this.activeModuleList.add(module);
        for (Value<?, ?> value : module.getValues()) {
            if (!(value instanceof ModeValue)) continue;
            ModeValue modeValue = (ModeValue)value;
            for (ModeSelection modeSelection : modeValue.getModes()) {
                SubModuleValue subModuleValue;
                if (!(modeSelection instanceof SubModuleValue) || !((SubModule)(subModuleValue = (SubModuleValue)modeSelection).getInstance()).isSubModuleEnabled()) continue;
                this.registerModule((Mod)subModuleValue.getInstance(), constraintGroups, false);
                module.registerSubModule(new SubModule[]{subModuleValue.getInstance()});
            }
        }
        if (enableImmediately) {
            module.setEnabled(true);
        }
    }

    private void registerTextGuiSettings() {
        ModRegistrationBuilder.create().setModule(new TextGuiSettings()).registerWith(this);
    }

    private void registerModuleWithCustomizer(Consumer consumer, Mod module) {
        ModRegistrationBuilder<Mod> builder = ModRegistrationBuilder.create().setModule(module);
        consumer.accept(builder);
        builder.registerWith(this);
    }

    public void finishModuleInitialization() {
        for (Mod mod : this.activeModulesByType.values()) {
            mod.onFinishModuleInitialization();
        }
        if (ForgeVersion.MC_1_8_9.L()) {
            if (MiukiClient.INSTANCE.isOnlineConnected()) {
                this.getMod(NoClickDelayHudModule.class).setEnabled(true);
                this.getMod(MouseDelayFix.class).setEnabled(true);
            }
            if (!this.getMod(MouseDelayFix.class).isEnabled()) {
                this.getMod(MouseDelayFix.class).setEnabled(true);
            }
        }
    }

    public String buildTranslationTemplate() {
        StringBuilder translations = new StringBuilder();
        for (Mod mod : this.collectMods()) {
            String moduleName = mod.getName();
            String moduleKey = moduleName.replace(" ", "_").toLowerCase();
            translations.append(moduleKey + "=" + moduleName);
            translations.append("\n");
            if (mod.getToolTip() != null && !mod.getToolTip().equals("")) {
                translations.append(moduleKey + ".tooltip=" + mod.getToolTip().replace("\n", " "));
                translations.append("\n");
            }
            for (Value<?, ?> value : mod.getValues()) {
                String valueName = value.getName();
                String valueKey = moduleKey + "." + value.getName().replace(" ", "_").toLowerCase();
                translations.append(valueKey + "=" + valueName);
                translations.append("\n");
                if (value.getDescription() == null || value.getDescription().isEmpty()) continue;
                String description = value.getDescription().replace("\n", " ");
                String tooltipKey = valueKey + ".tooltip";
                translations.append(tooltipKey + "=" + description);
                translations.append("\n");
            }
        }
        return translations.toString();
    }

    private static Exception propagateException(Exception exception) {
        return exception;
    }

    @EventHandler
    public void onModuleStateChanged(EventModStateChange eventModStateChange) {
        Mod mod = eventModStateChange.getModule();
        if (mod.isEnabled()) {
            this.enabledModules.add(mod);
        } else {
            this.enabledModules.remove(mod);
        }
        for (Mod mod2 : this.getMods()) {
            mod2.U(mod);
        }
        if (ClientSettings.INSTANCE.isInputEnabled() && mod.q$src$Z$12h8h4c() && MiukiClient.INSTANCE.getPublicProfileSettings().toggleAlerts.getEffectiveValue().booleanValue() && !this.suppressStateNotifications) {
            mod.showToggleNotification();
        }
    }

    @EventHandler
    public void onModuleEnabled(EventModStateChange eventModStateChange) {
        Mod mod = eventModStateChange.getModule();
        if (eventModStateChange.isEnabled()) {
            mod.j();
        }
    }

    private static void addMinecraft1214Constraint(ModRegistrationBuilder modRegistrationBuilder) {
        modRegistrationBuilder.addVersionConstraint(ForgeVersion.MC_1_21_4.n());
    }

    static {
        ModManager.setLegacyCategoryComponents(new GuiComponent[4]);
    }

    private void registerHudModules() {
        ModRegistrationBuilder.create().setModule(new FreeLookHudModule()).registerWith(this);
        ModRegistrationBuilder.create().setModule(new NoClickDelayHudModule()).addVersionConstraint(ForgeVersion.MC_1_7_10.N()).registerWith(this);
        ModRegistrationBuilder.create().setModule(new MouseDelayFix()).addVersionConstraint(ForgeVersion.MC_1_8_9.S()).registerWith(this);
        this.registerModules(Stream.of(new KeystrokesHudModule(), new ClockHudModule(), new PotionEffectsHudModule()));
        ModRegistrationBuilder.create().setModule(new BlockhitAnimationHudModule()).addVersionConstraint(ForgeVersion.MC_1_8_9.S()).registerWith(this);
        this.registerModules(Stream.of(new NoHurtDelayHudModule(), new ArmorStatusHudModule(), new CompassHudModule(), new WeatherChangerHudModule(), new NoHurtCameraHudModule(), new TimeChangerHudModule(), new CoordinatesHudModule(), new FpsDisplayHudModule(), new ReachDisplayHudModule(), new NoFogHudModule(), new BlockOverlayHudModule()));
        ModRegistrationBuilder.create().setModule(new BlockRenderColorOverrideHudModule()).addVersionConstraints(ForgeVersion.MC_1_7_10.N(), ForgeVersion.MC_1_16_5.b()).registerWith(this);
        this.registerModules(Stream.of(new ScoreboardHudModule(), new InventoryBlurHudModule()), ModManager::addMinecraft1206Constraint);
    }

    public int countEnabledModules(Category category) {
        int count = 0;
        for (Mod mod : this.activeModulesByType.values()) {
            if (mod.getCategory() != category || !mod.isEnabled()) continue;
            ++count;
        }
        return count;
    }

    @Nullable
    public XRay getXRayModule() {
        return this.xrayModule;
    }

    public JsonArray toJson(boolean includeDefaults) {
        JsonArray serializedModules = new JsonArray();
        for (Mod mod : this.getTopLevelModules()) {
            JsonObject serializedModule = mod.toJson(includeDefaults);
            if (serializedModule == null) continue;
            serializedModules.add((JsonElement)serializedModule);
        }
        return serializedModules;
    }

    public JsonObject getEnabledHudModuleStates() {
        JsonObject enabledStates = new JsonObject();
        for (Mod mod : this.getAllModules()) {
            if (!(mod instanceof HudModule) || !mod.isEnabled()) continue;
            enabledStates.addProperty(mod.getName(), Boolean.valueOf(mod.isEnabled()));
        }
        return enabledStates;
    }

    public static GuiComponent[] getLegacyCategoryComponents() {
        return legacyCategoryComponents;
    }

    private static void addBacktrackVersionConstraints(ModRegistrationBuilder modRegistrationBuilder) {
        modRegistrationBuilder.addVersionConstraint(ForgeVersion.MC_1_8_9.H()).addVersionConstraint(ForgeVersion.MC_1_21_4.n());
    }

    public void applyHudModuleStates(JsonObject enabledStates) {
        for (Mod mod : this.collectMods()) {
            if (!(mod instanceof HudModule) || !enabledStates.has(mod.getName())) continue;
            boolean enabled = enabledStates.get(mod.getName()).getAsBoolean();
            if (mod.isEnabled() == enabled) continue;
            mod.setEnabled(enabled);
        }
    }

    private static void addMinecraft189Constraint(ModRegistrationBuilder modRegistrationBuilder) {
        modRegistrationBuilder.addVersionConstraint(ForgeVersion.MC_1_8_9.H());
    }

    public <T extends Mod> T getMod(Class<T> clazz) {
        return (T)((Mod)this.activeModulesByType.get(clazz));
    }

    public boolean isOtherInventoryActionActive(Class<? extends InventoryActionModule> moduleType) {
        for (Mod mod : this.activeModulesByType.values()) {
            if (mod.getClass() == moduleType || !(mod instanceof InventoryActionModule)) continue;
            InventoryActionModule inventoryActionModule = (InventoryActionModule)((Object)mod);
            if (!mod.isEnabled() || !inventoryActionModule.isPerformingInventoryAction()) continue;
            return true;
        }
        return false;
    }

    public void disableNonHudModules() {
        this.suppressStateNotifications = true;
        for (Mod mod : this.collectMods()) {
            if (mod.getCategory() == Category.NONE || !mod.isEnabled() || mod instanceof HudModule) continue;
            mod.setEnabled(false);
        }
        this.suppressStateNotifications = false;
    }

    public Mod getMod(String name) {
        for (Map.Entry<Class<? extends Mod>, Mod> entry : this.activeModulesByType.entrySet()) {
            if (!((Mod)entry.getValue()).getName().equals(name)) continue;
            return (Mod)entry.getValue();
        }
        return null;
    }

    private static void addMinecraft1710Constraint(ModRegistrationBuilder modRegistrationBuilder) {
        modRegistrationBuilder.addVersionConstraint(ForgeVersion.MC_1_7_10.N());
    }

    public List<Mod> getProfileModules(JsonObject enabledModuleStates) {
        ArrayList<Mod> modules = new ArrayList<Mod>();
        for (Mod mod : this.collectMods()) {
            if (!enabledModuleStates.has(mod.getName()) || !mod.isVisible() || mod.getCategory() == Category.NONE) continue;
            modules.add(mod);
        }
        return modules;
    }

    public Collection<Mod> getAllModules() {
        return this.allModulesByType.values();
    }

    private static void addMinecraft1165Constraint(ModRegistrationBuilder modRegistrationBuilder) {
        modRegistrationBuilder.addVersionConstraint(ForgeVersion.MC_1_16_5.b());
    }

    private static void noAdditionalConstraints(ModRegistrationBuilder modRegistrationBuilder) {
    }

    public Collection<Mod> collectMods() {
        return this.activeModulesByType.values();
    }

    public void loadJson(JsonArray serializedModules) {
        for (int index = 0; index < serializedModules.size(); ++index) {
            JsonObject serializedModule;
            JsonElement element = serializedModules.get(index);
            if (!element.isJsonObject() || element.isJsonNull() || (serializedModule = element.getAsJsonObject()).get("name") == null || serializedModule.get("name").isJsonNull()) continue;
            String moduleName = serializedModule.get("name").getAsString();
            for (Mod mod : this.getTopLevelModules()) {
                try {
                    if (!mod.getName().equalsIgnoreCase(moduleName)) continue;
                    mod.loadJson(serializedModule);
                }
                catch (Exception exception) {
                    MiukiClient.debugLog(mod.getName());
                    MiukiClient.logThrowable(exception);
                }
            }
        }
    }

    public void disableHiddenModules() {
        int disabledCount = 0;
        for (Mod mod : this.collectMods()) {
            if (mod.isVisible() || mod instanceof ClientSettings || mod.getGuiColor() == 0 || !mod.isEnabled()) continue;
            ++disabledCount;
            mod.toggle();
        }
        if (disabledCount > 0) {
            MiukiClient.INSTANCE.getNotificationManager().show("Hidden Disabled", disabledCount + " module(s) have been disabled!", NotificationType.WARNING, 2500L);
        }
    }

    public ModManager() {
        GuiComponent[] legacyComponentsSnapshot = Category.getLegacyComponents();
        Object[] discardedSlotStorage = new Object[877];
        Array.newInstance(Long.TYPE, 837);
        Array.newInstance(Byte.TYPE, 904);
        Array.newInstance(Float.TYPE, 627);
        Array.newInstance(Short.TYPE, 845);
        Array.newInstance(Object.class, 823);
        Array.newInstance(Character.TYPE, 598);
        Array.newInstance(Double.TYPE, 654);
        GuiComponent[] preservedLegacyComponents = legacyComponentsSnapshot;
        Array.newInstance(Integer.TYPE, 556);
        Array.newInstance(Boolean.TYPE, 506);
        this.allModulesByType = new LinkedHashMap();
        this.activeModulesByType = new LinkedHashMap();
        this.enabledModules = new HashSet();
        this.activeModuleList = new ArrayList();
        this.profileSwitchNotification = new ReusableTextNotification(NotificationType.INFO, "", "", 2000L);
        if (GuiComponent.getLegacyComponentState() == null) {
            Category.setLegacyComponents(new GuiComponent[1]);
        }
    }

    public ArrayList<Mod> getActiveModuleList() {
        return this.activeModuleList;
    }

    private static void addBedPlatesVersionConstraints(ModRegistrationBuilder modRegistrationBuilder) {
        modRegistrationBuilder.addVersionConstraints(ForgeVersion.MC_1_7_10.N(), ForgeVersion.MC_1_20_6.b());
    }
}
