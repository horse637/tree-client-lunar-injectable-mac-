package me.horse.port.util.prediction;
import me.horse.port.Engine;
import net.minecraft.client.Minecraft;
public final class MotionPredictionFlags {
    public MotionPredictor predictor;
    public Object field8;
    public MotionPredictionFlags(MotionPredictor predictor) { this.predictor = predictor; }
    public void before(MotionSimulator previous, MotionSimulator current) {
        var player = Minecraft.getMinecraft().thePlayer;
        if (player == null) return;
        if (!current.onGround && previous.onGround && !previous.field13)
            predictor.jumpTicks = StepHistoryHelper.hasRecentStep(player, 10) ? 11 : 3;
    }
    public void after(MotionSimulator previous, MotionSimulator current) {
        var player = Minecraft.getMinecraft().thePlayer;
        if (player == null || current.speed == 0.0) return;
        if (!previous.onGround || current.onGround) {
            if (predictor.jumpTicks >= 1) {
                if (predictor.jumpTicks >= 3) StepHistoryHelper.hasRecentStep(player, 13);
                java.util.Objects.requireNonNull(Engine.movementPredictor.limits);
            }
            java.util.Objects.requireNonNull(Engine.movementPredictor);
        } else java.util.Objects.requireNonNull(Engine.movementPredictor.limits);
    }
}
