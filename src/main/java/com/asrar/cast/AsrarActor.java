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
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;
import java.util.UUID;

public class AsrarActor extends PathAwareEntity {
    private UUID followTarget;
    private int dialogueIndex = 0;
    private int followCooldown = 0;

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

    public void follow(PlayerEntity player) {
        this.followTarget = player.getUuid();
        this.followCooldown = 0;
    }

    public void stopFollowing() {
        this.followTarget = null;
        this.getNavigation().stop();
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.getEntityWorld().isClient && this.followTarget != null && ++this.followCooldown >= 12) {
            this.followCooldown = 0;
            PlayerEntity target = this.getEntityWorld().getPlayerByUuid(this.followTarget);
            if (target == null || !target.isAlive()) {
                stopFollowing();
            } else if (this.squaredDistanceTo(target) > 6.25) {
                this.getNavigation().startMovingTo(target, 1.12);
            } else {
                this.getNavigation().stop();
                this.getLookControl().lookAt(target, 30.0f, 30.0f);
            }
        }
    }

    @Override
    public ActionResult interactMob(PlayerEntity player, Hand hand) {
        if (!this.getEntityWorld().isClient && player instanceof ServerPlayerEntity serverPlayer) {
            serverPlayer.sendMessage(Text.literal(dialogueLine()), false);
        }
        return ActionResult.SUCCESS;
    }

    private String dialogueLine() {
        String role = this.getType() == AsrarCastMod.ADAM ? "آدم"
                : this.getType() == AsrarCastMod.SAIF ? "سيف"
                : this.getType() == AsrarCastMod.LAYAN ? "ليان"
                : this.getType() == AsrarCastMod.RAED ? "رائد" : "المجهول";
        String[] lines;
        if (this.getType() == AsrarCastMod.ADAM) lines = new String[]{"خلونا نفهم شنو اللي دا يصير.", "لازم نكتشف سر المدينة.", "ابقوا قريبين مني."};
        else if (this.getType() == AsrarCastMod.SAIF) lines = new String[]{"ها؟ أكو مغامرة؟ يلا بينا!", "بس أحد يضمنلي ماكو كريبر؟", "آني جوعان... وين الأكل؟"};
        else if (this.getType() == AsrarCastMod.LAYAN) lines = new String[]{"انتبهوا للتفاصيل، أكو شيء مو طبيعي.", "خل نفكر قبل لا نتصرف.", "لقيت دليلاً جديداً."};
        else if (this.getType() == AsrarCastMod.RAED) lines = new String[]{"أنتم لا تعرفون الحقيقة كاملة.", "هذه المدينة تخفي أكثر مما تتصورون.", "لا تتدخلوا فيما لا يعنيكم."};
        else lines = new String[]{"...", "أنا أعرف ما حدث هنا.", "لا تثقوا بكل من تقابلونه."};
        String line = lines[dialogueIndex % lines.length];
        dialogueIndex++;
        return "<" + role + "> " + line;
    }
}
