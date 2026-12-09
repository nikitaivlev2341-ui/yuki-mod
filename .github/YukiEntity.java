package com.yukimod.entity;

import com.yukimod.YukiMod;
import com.yukimod.entity.Dialogue.Cat;
import java.util.EnumSet;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class YukiEntity extends PathAwareEntity {
    private static final TrackedData<Integer> OUTFIT = DataTracker.registerData(YukiEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Integer> LEGWEAR = DataTracker.registerData(YukiEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Integer> EMOTION = DataTracker.registerData(YukiEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Integer> TRUST = DataTracker.registerData(YukiEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Boolean> CARRIED = DataTracker.registerData(YukiEntity.class, TrackedDataHandlerRegistry.BOOLEAN);

    public static final int MAX_TRUST = 1000;
    public static final int[] LEVELS = {0, 100, 300, 600, 900};
    public static final String[] LEVEL_NAMES = {"Незнайомка", "Знайома", "Подруга", "Близька", "Найдорожча"};

    private UUID ownerUuid;
    private double lastHitY;
    private int emotionTimer, talkCooldown, patCooldown, hugCooldown, giftCooldown;
    private int heat, idleTimer = 600, coldTimer = 600, unseen, sneakHold, carryTalk, carryTrustTimer;
    private boolean needRelease;

    public YukiEntity(EntityType<? extends PathAwareEntity> type, World world) {
        super(type, world);
        this.setPersistent();
        this.setCustomName(Text.literal("Юкі"));
        this.setCustomNameVisible(true);
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return MobEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 20.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.27);
    }

    @Override
    protected void initGoals() {
        goalSelector.add(0, new SwimGoal(this));
        goalSelector.add(2, new FollowOwnerGoal(this));
        goalSelector.add(5, new WanderAroundFarGoal(this, 0.8));
        goalSelector.add(6, new LookAtEntityGoal(this, PlayerEntity.class, 8.0f));
        goalSelector.add(7, new LookAroundGoal(this));
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        dataTracker.startTracking(OUTFIT, 0);
        dataTracker.startTracking(LEGWEAR, 0);
        dataTracker.startTracking(EMOTION, 0);
        dataTracker.startTracking(TRUST, 0);
        dataTracker.startTracking(CARRIED, false);
    }

    // ---------- стан ----------
    public Outfit getOutfit() { return Outfit.byIndex(dataTracker.get(OUTFIT)); }
    public Legwear getLegwear() { return Legwear.byIndex(dataTracker.get(LEGWEAR)); }
    public Emotion getEmotion() { return Emotion.byIndex(dataTracker.get(EMOTION)); }
    public int getTrust() { return dataTracker.get(TRUST); }
    public boolean isCarried() { return dataTracker.get(CARRIED); }

    public int getLevel() {
        int t = getTrust(), lvl = 0;
        for (int i = 0; i < LEVELS.length; i++) if (t >= LEVELS[i]) lvl = i;
        return lvl;
    }

    private PlayerEntity getOwner() { return ownerUuid == null ? null : getWorld().getPlayerByUuid(ownerUuid); }
    private int warmth() { return getOutfit().warmth + getLegwear().warmth; }

    private void setEmotion(Emotion e, int ticks) {
        dataTracker.set(EMOTION, e.ordinal());
        emotionTimer = ticks;
        if (getWorld() instanceof ServerWorld sw && e != Emotion.NEUTRAL) {
            sw.spawnParticles(e.particle, getX(), getY() + 2.0, getZ(), e.count, 0.3, 0.2, 0.3, 0.02);
            if (e.sound != null) playSound(e.sound, 1.0f, 1.25f);
        }
    }

    private void say(PlayerEntity p, Cat cat, Emotion e) {
        String line = Dialogue.pick(cat, getLevel(), random);
        p.sendMessage(Text.literal("Юкі ").formatted(Formatting.AQUA)
                .append(Text.literal("› ").formatted(Formatting.DARK_GRAY))
                .append(Text.literal(line).formatted(Formatting.WHITE)), false);
        setEmotion(e, 60);
    }

    private void addTrust(int delta, PlayerEntity p) {
        int before = getLevel();
        dataTracker.set(TRUST, Math.max(0, Math.min(MAX_TRUST, getTrust() + delta)));
        int after = getLevel();
        if (p != null && after > before) say(p, Cat.LEVEL_UP, Emotion.LOVE);
    }

    private void showTrust(PlayerEntity p) {
        int filled = getTrust() * 10 / MAX_TRUST;
        StringBuilder bar = new StringBuilder();
        for (int i = 0; i < 10; i++) bar.append(i < filled ? '❤' : '·');
        p.sendMessage(Text.literal("Довіра: ").formatted(Formatting.AQUA)
                .append(Text.literal(bar.toString()).formatted(Formatting.RED))
                .append(Text.literal("  " + getTrust() + "/" + MAX_TRUST + " (" + LEVEL_NAMES[getLevel()] + ")").formatted(Formatting.GRAY)), true);
    }

    // ---------- взаємодія мишкою ----------
    /** Запам'ятовуємо, у яку частину тіла клікнули (голова / тулуб). */
    @Override
    public ActionResult interactAt(PlayerEntity player, Vec3d hitPos, Hand hand) {
        lastHitY = hitPos.y;
        return ActionResult.PASS;
    }

    @Override
    protected ActionResult interactMob(PlayerEntity player, Hand hand) {
        if (hand != Hand.MAIN_HAND) return ActionResult.PASS;
        if (getWorld().isClient) return ActionResult.SUCCESS;

        if (ownerUuid == null) {
            ownerUuid = player.getUuid();
            say(player, Cat.FIRST, Emotion.WAVE);
            return ActionResult.SUCCESS;
        }
        if (!player.getUuid().equals(ownerUuid)) {
            say(player, Cat.STRANGER, Emotion.SHY);
            return ActionResult.SUCCESS;
        }

        ItemStack held = player.getMainHandStack();

        if (held.isOf(YukiMod.WARDROBE)) {
            int n = Outfit.values().length;
            int idx = (dataTracker.get(OUTFIT) + (player.isSneaking() ? n - 1 : 1)) % n;
            dataTracker.set(OUTFIT, idx);
            player.sendMessage(Text.literal("Одяг: " + getOutfit().title).formatted(Formatting.AQUA), true);
            addTrust(1, player);
            say(player, Cat.OUTFIT, Emotion.HAPPY);
            return ActionResult.SUCCESS;
        }
        if (held.isOf(YukiMod.LEGWEAR_BOX)) {
            int n = Legwear.values().length;
            int idx = (dataTracker.get(LEGWEAR) + (player.isSneaking() ? n - 1 : 1)) % n;
            dataTracker.set(LEGWEAR, idx);
            player.sendMessage(Text.literal("Ноги: " + getLegwear().title).formatted(Formatting.AQUA), true);
            addTrust(1, player);
            say(player, Cat.LEGWEAR, Emotion.SHY);
            return ActionResult.SUCCESS;
        }
        if (held.isFood()) {
            if (giftCooldown > 0) { say(player, Cat.GIFT_FULL, Emotion.SHY); return ActionResult.SUCCESS; }
            if (!player.getAbilities().creativeMode) held.decrement(1);
            playSound(SoundEvents.ENTITY_GENERIC_EAT, 1.0f, 1.0f);
            giftCooldown = 400;
            addTrust(8, player);
            say(player, Cat.GIFT, Emotion.HAPPY);
            if (getLevel() >= 2 && isOnGround()) setVelocity(0, 0.25, 0);
            showTrust(player);
            return ActionResult.SUCCESS;
        }
        if (!held.isEmpty()) return ActionResult.PASS;

        // порожня рука
        if (player.isSneaking()) { tryPickUp(player); return ActionResult.SUCCESS; }
        if (spammed(player)) return ActionResult.SUCCESS;

        boolean head = lastHitY > getHeight() * 0.78;
        if (head) {
            if (patCooldown <= 0) { addTrust(getLevel() == 0 ? 1 : 3, player); patCooldown = 60; }
            say(player, Cat.PAT, getLevel() == 0 ? Emotion.SHY : getLevel() >= 3 ? Emotion.LOVE : Emotion.HAPPY);
        } else {
            if (getLevel() == 0) { say(player, Cat.REFUSE_HUG, Emotion.SURPRISED); }
            else {
                if (hugCooldown <= 0) { addTrust(5, player); hugCooldown = 100; }
                say(player, Cat.HUG, Emotion.LOVE);
            }
        }
        showTrust(player);
        return ActionResult.SUCCESS;
    }

    /** ЛКМ порожньою рукою — «бупнути» по носі (без шкоди). */
    @Override
    public boolean handleAttack(Entity attacker) {
        if (attacker instanceof PlayerEntity p && p.getMainHandStack().isEmpty() && !p.isSneaking()) {
            if (!getWorld().isClient && p.getUuid().equals(ownerUuid) && !spammed(p)) say(p, Cat.POKE, Emotion.SURPRISED);
            return true;
        }
        return super.handleAttack(attacker);
    }

    private boolean spammed(PlayerEntity p) {
        heat++;
        if (heat > 7) {
            heat = 4;
            addTrust(-2, null);
            say(p, Cat.SPAM, Emotion.ANGRY);
            return true;
        }
        return false;
    }

    // ---------- на руки ----------
    private void tryPickUp(PlayerEntity p) {
        if (getLevel() < 2) { say(p, Cat.REFUSE_CARRY, Emotion.SURPRISED); return; }
        dataTracker.set(CARRIED, true);
        setNoGravity(true);
        getNavigation().stop();
        needRelease = true; sneakHold = 0; carryTalk = 200; carryTrustTimer = 0;
        say(p, Cat.CARRY_START, Emotion.SHY);
        p.sendMessage(Text.literal("Утримуй Shift ~1 сек, щоб поставити її на землю").formatted(Formatting.GRAY), true);
    }

    private void putDown(PlayerEntity p) {
        dataTracker.set(CARRIED, false);
        setNoGravity(false);
        if (p != null) say(p, Cat.CARRY_END, Emotion.HAPPY);
    }

    private void tickCarried() {
        PlayerEntity o = getOwner();
        if (o == null || !o.isAlive() || o.isSpectator()) { putDown(null); return; }
        if (!o.isSneaking()) { needRelease = false; sneakHold = 0; }
        else if (!needRelease && ++sneakHold > 25) { putDown(o); return; }

        double rad = Math.toRadians(o.getYaw());
        double x = o.getX() - Math.sin(rad) * 0.6, z = o.getZ() + Math.cos(rad) * 0.6;
        float yaw = o.getYaw() + 180f;
        refreshPositionAndAngles(x, o.getY() + 0.1, z, yaw, 0f);
        setHeadYaw(yaw); setBodyYaw(yaw);
        setVelocity(Vec3d.ZERO);
        fallDistance = 0;

        if (--carryTalk <= 0) { carryTalk = 300 + random.nextInt(300); say(o, Cat.CARRY_IDLE, Emotion.LOVE); }
        if (++carryTrustTimer >= 200) { carryTrustTimer = 0; addTrust(1, o); }
    }

    // ---------- тік ----------
    @Override
    public void tick() {
        super.tick();
        if (getWorld().isClient) return;

        if (patCooldown > 0) patCooldown--;
        if (hugCooldown > 0) hugCooldown--;
        if (giftCooldown > 0) giftCooldown--;
        if (talkCooldown > 0) talkCooldown--;
        if (age % 40 == 0 && heat > 0) heat--;
        if (emotionTimer > 0 && --emotionTimer == 0) dataTracker.set(EMOTION, 0);

        if (isCarried()) { tickCarried(); return; }

        PlayerEntity o = getOwner();
        if (o == null) return;
        double d2 = squaredDistanceTo(o);

        // привітання після довгої розлуки
        if (d2 > 24 * 24) unseen++;
        else {
            if (unseen > 6000 && d2 < 64) say(o, Cat.GREET, Emotion.WAVE);
            unseen = 0;
        }
        if (d2 > 16 * 16) return;

        boolean coldBiome = getWorld().getBiome(getBlockPos()).value().getTemperature() < 0.15f;

        if (--coldTimer <= 0) {
            coldTimer = 600 + random.nextInt(300);
            if (coldBiome && warmth() < 2) say(o, Cat.COLD, Emotion.COLD);
        }
        if (--idleTimer <= 0) {
            idleTimer = 1200 + random.nextInt(1200);
            if (getWorld().isRaining() && coldBiome) say(o, Cat.SNOW, Emotion.HAPPY);
            else if (getWorld().isNight()) say(o, Cat.NIGHT, Emotion.SHY);
            else say(o, Cat.IDLE, Emotion.HAPPY);
        }
    }

    // ---------- інше ----------
    @Override
    public boolean damage(DamageSource src, float amount) {
        boolean r = super.damage(src, amount);
        if (r && !getWorld().isClient) {
            PlayerEntity o = getOwner();
            if (o != null) {
                if (src.getAttacker() == o) addTrust(-15, null);
                if (talkCooldown <= 0) { talkCooldown = 100; say(o, Cat.HURT, Emotion.SAD); }
            }
        }
        return r;
    }

    @Override public boolean isInvulnerableTo(DamageSource s) {
        return (isCarried() && !s.isOf(DamageTypes.OUT_OF_WORLD)) || super.isInvulnerableTo(s);
    }
    @Override public boolean isPushable() { return !isCarried() && super.isPushable(); }
    @Override public boolean canHit() { return !isCarried() && super.canHit(); }
    @Override public boolean isAiDisabled() { return isCarried() || super.isAiDisabled(); }
    @Override public boolean canImmediatelyDespawn(double d) { return false; }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putInt("Trust", getTrust());
        nbt.putInt("Outfit", dataTracker.get(OUTFIT));
        nbt.putInt("Legwear", dataTracker.get(LEGWEAR));
        if (ownerUuid != null) nbt.putUuid("Owner", ownerUuid);
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        dataTracker.set(TRUST, nbt.getInt("Trust"));
        dataTracker.set(OUTFIT, nbt.getInt("Outfit"));
        dataTracker.set(LEGWEAR, nbt.getInt("Legwear"));
        if (nbt.containsUuid("Owner")) ownerUuid = nbt.getUuid("Owner");
    }

    /** Йде за власником, коли довіра >= 150. */
    private static class FollowOwnerGoal extends Goal {
        private final YukiEntity y;
        private int timer;
        FollowOwnerGoal(YukiEntity y) { this.y = y; setControls(EnumSet.of(Control.MOVE, Control.LOOK)); }
        @Override public boolean canStart() {
            PlayerEntity o = y.getOwner();
            return o != null && y.getTrust() >= 150 && !y.isCarried() && y.squaredDistanceTo(o) > 20.25;
        }
        @Override public boolean shouldContinue() {
            PlayerEntity o = y.getOwner();
            return o != null && !y.isCarried() && y.squaredDistanceTo(o) > 6.25;
        }
        @Override public void tick() {
            PlayerEntity o = y.getOwner();
            if (o == null) return;
            y.getLookControl().lookAt(o, 10f, y.getMaxLookPitchChange());
            if (--timer <= 0) {
                timer = 10;
                if (y.squaredDistanceTo(o) > 400) y.refreshPositionAndAngles(o.getX() + 1, o.getY(), o.getZ(), y.getYaw(), 0);
                else y.getNavigation().startMovingTo(o, 1.15);
            }
        }
        @Override public void stop() { y.getNavigation().stop(); }
    }
}
