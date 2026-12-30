package com.asrar.cast;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

public class AsrarActor extends PathAwareEntity {
    private UUID followTarget;
    private int followCooldown;
    private int trust;
    private AiReply.Mood mood = AiReply.Mood.CALM;
    private boolean aiPending;
    private int socialCooldown = 160;
    private BlockPos homePos;
    private int routineCooldown;
    private final Deque<String> memories = new ArrayDeque<>();

    public AsrarActor(EntityType<? extends PathAwareEntity> type, World world) {
        super(type, world);
        this.setCanPickUpLoot(false);
        this.setPersistent();
    }
    public static DefaultAttributeContainer.Builder createAttributes() {
        return MobEntity.createMobAttributes()
                .add(EntityAttributes.MAX_HEALTH, 24.0)
                .add(EntityAttributes.MOVEMENT_SPEED, 0.27)
                .add(EntityAttributes.FOLLOW_RANGE, 32.0);
    }
    @Override
    protected void initGoals() {
        this.goalSelector.add(1, new SwimGoal(this));
        this.goalSelector.add(5, new LookAtEntityGoal(this, PlayerEntity.class, 12.0f));
        this.goalSelector.add(7, new WanderAroundFarGoal(this, 0.72));
        this.goalSelector.add(8, new LookAroundGoal(this));
    }
    public boolean isAdam() { return this.getType() == AsrarCastMod.ADAM; }
    public boolean isSaif() { return this.getType() == AsrarCastMod.SAIF; }
    public boolean isLayan() { return this.getType() == AsrarCastMod.LAYAN; }
    public boolean isRaed() { return this.getType() == AsrarCastMod.RAED; }
    public boolean isUnknown() { return this.getType() == AsrarCastMod.UNKNOWN; }
    public String getRoleName() {
        if (isAdam()) return "آدم";
        if (isSaif()) return "سيف";
        if (isLayan()) return "ليان";
        if (isRaed()) return "رائد";
        return "المجهول";
    }
    public void follow(PlayerEntity player) {
        this.followTarget = player.getUuid();
        this.followCooldown = 0;
    }
    public void stopFollowing() {
        this.followTarget = null;
        this.getNavigation().stop();
    }
    public void setHome(BlockPos pos) {
        this.homePos = pos.toImmutable();
        this.routineCooldown = 0;
    }
    public BlockPos getHome() { return homePos; }
    public void adjustTrust(int amount) { this.trust = Math.max(-5, Math.min(5, this.trust + amount)); }
    public AiReply.Mood getMood() { return mood; }
    public String getMoodLabel() {
        return switch (mood) {
            case HAPPY -> "سعيد";
            case AFRAID -> "خائف";
            case ANGRY -> "غاضب";
            case CURIOUS -> "فضولي";
            case SAD -> "حزين";
            default -> "هادئ";
        };
    }
    private String memorySummary() {
        String recent = memories.isEmpty() ? "لا توجد ذكريات سابقة مع هذا اللاعب."
                : memories.stream().collect(Collectors.joining(" | "));
        return "مستوى الثقة: " + trust + ". الحالة العاطفية الحالية: " + getMoodLabel() + ". " + recent;
    }
    private void remember(String playerName, String message, String answer) {
        String entry = playerName + ": " + message.replace('\n', ' ') + " => " + answer.replace('\n', ' ');
        memories.addLast(entry.length() > 220 ? entry.substring(0, 217) + "..." : entry);
        while (memories.size() > 6) memories.removeFirst();
    }
    public void talkTo(ServerPlayerEntity player, String message) {
        if (aiPending) {
            player.sendMessage(Text.literal("[" + getRoleName() + "] لحظة، دا أفكر بالجواب..."), false);
            return;
        }
        if (!(this.getEntityWorld() instanceof ServerWorld serverWorld)) return;
        aiPending = true;
        String playerName = player.getName().getString();
        AiReply fallback = ActorBrain.offline(this, playerName, message);
        CompletableFuture<AiReply> response = AiService.reply(
                ActorBrain.persona(this), getRoleName(), playerName, message, memorySummary(), fallback);
        response.whenComplete((reply, error) -> serverWorld.getServer().execute(() -> {
            aiPending = false;
            if (this.isRemoved() || !player.isAlive()) return;
            AiReply safeReply = reply == null ? fallback : reply;
            switch (safeReply.action()) {
                case FOLLOW -> follow(player);
                case STOP -> stopFollowing();
                case LOOK -> this.getLookControl().lookAt(player, 30.0f, 30.0f);
                default -> { }
            }
            mood = safeReply.mood();
            adjustTrust(safeReply.trustDelta());
            remember(playerName, message, safeReply.say());
            player.sendMessage(Text.literal("[" + getRoleName() + " · " + getMoodLabel() + "] " + safeReply.say()), false);
        }));
    }
    @Override
    public void tick() {
        super.tick();
        if (this.getEntityWorld() instanceof ServerWorld serverWorld) {
            trySocialize(serverWorld);
            runDailyRoutine(serverWorld);
        }
        if (!this.getEntityWorld().isClient && this.followTarget != null && ++this.followCooldown >= 12) {
            this.followCooldown = 0;
            PlayerEntity target = this.getEntityWorld().getPlayerByUuid(this.followTarget);
            if (target == null || !target.isAlive()) stopFollowing();
            else if (this.squaredDistanceTo(target) > 6.25) this.getNavigation().startMovingTo(target, 1.12);
            else {
                this.getNavigation().stop();
                this.getLookControl().lookAt(target, 30.0f, 30.0f);
            }
        }
    }
    private void runDailyRoutine(ServerWorld world) {
        if (homePos == null || followTarget != null || aiPending || ++routineCooldown < 40) return;
        routineCooldown = 0;

        long dayTime = world.getTimeOfDay() % 24000L;
        boolean night = dayTime >= 13000L && dayTime < 23000L;
        double distance = this.squaredDistanceTo(homePos.getX() + 0.5, homePos.getY(), homePos.getZ() + 0.5);

        if (night && distance > 9.0) {
            this.getNavigation().startMovingTo(
                    homePos.getX() + 0.5, homePos.getY(), homePos.getZ() + 0.5, 0.85);
        } else if (!night && distance > 576.0) {
            this.getNavigation().startMovingTo(
                    homePos.getX() + 0.5, homePos.getY(), homePos.getZ() + 0.5, 0.8);
        } else if (night && distance <= 9.0) {
            this.getNavigation().stop();
        }
    }

    private void trySocialize(ServerWorld world) {
        if (socialCooldown > 0) {
            socialCooldown--;
            return;
        }
        socialCooldown = 220;
        if (followTarget != null || aiPending || this.isRemoved()) return;

        AsrarActor partner = world.getEntitiesByClass(
                        AsrarActor.class,
                        this.getBoundingBox().expand(4.5),
                        other -> other != this && other.isAlive()
                                && other.followTarget == null && !other.aiPending)
                .stream()
                .min(java.util.Comparator.comparingDouble(this::squaredDistanceTo))
                .orElse(null);

        if (partner == null || this.getUuid().compareTo(partner.getUuid()) > 0) return;

        partner.socialCooldown = Math.max(partner.socialCooldown, 220);
        String firstLine = ActorBrain.socialLine(this, partner);
        String secondLine = ActorBrain.socialLine(partner, this);
        this.mood = ActorBrain.socialMood(this);
        partner.mood = ActorBrain.socialMood(partner);

        for (ServerPlayerEntity viewer : world.getPlayers()) {
            if (viewer.squaredDistanceTo(this) <= 36.0 * 36.0) {
                viewer.sendMessage(Text.literal("[" + getRoleName() + " · " + getMoodLabel() + "] " + firstLine), false);
                viewer.sendMessage(Text.literal("[" + partner.getRoleName() + " · " + partner.getMoodLabel() + "] " + secondLine), false);
            }
        }

        remember(partner.getRoleName(), firstLine, secondLine);
        partner.remember(getRoleName(), secondLine, firstLine);
    }

    @Override
    public ActionResult interactMob(PlayerEntity player, Hand hand) {
        if (!this.getEntityWorld().isClient && hand == Hand.MAIN_HAND && player instanceof ServerPlayerEntity serverPlayer) {
            talkTo(serverPlayer, "ابدأ حديثاً طبيعياً معي وعلّق على الوضع الحالي.");
        }
        return ActionResult.SUCCESS;
    }
    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        if (homePos != null) {
            nbt.putInt("AsrarHomeX", homePos.getX());
            nbt.putInt("AsrarHomeY", homePos.getY());
            nbt.putInt("AsrarHomeZ", homePos.getZ());
            nbt.putBoolean("AsrarHasHome", true);
        }
        nbt.putInt("AsrarTrust", trust);
        nbt.putString("AsrarMood", mood.name());
        nbt.putString("AsrarHistory", memories.stream().collect(Collectors.joining("\n")));
    }
    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        if (nbt.getBoolean("AsrarHasHome", false)) {
            homePos = new BlockPos(nbt.getInt("AsrarHomeX"), nbt.getInt("AsrarHomeY"), nbt.getInt("AsrarHomeZ"));
        } else {
            homePos = null;
        }
        trust = Math.max(-5, Math.min(5, nbt.getInt("AsrarTrust")));
        try {
            mood = AiReply.Mood.valueOf(nbt.getString("AsrarMood", "CALM"));
        } catch (IllegalArgumentException ignored) {
            mood = AiReply.Mood.CALM;
        }
        memories.clear();
        String history = nbt.getString("AsrarHistory", "");
        if (!history.isBlank()) {
            for (String entry : history.split("\n")) {
                if (!entry.isBlank()) memories.addLast(entry);
                while (memories.size() > 6) memories.removeFirst();
            }
        }
    }
}
