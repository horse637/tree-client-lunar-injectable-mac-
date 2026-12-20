package me.horse.port.mc;

import me.horse.port.event.EventBus;
import me.horse.port.event.MouseDeltaEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.util.MathHelper;

public final class EntityRendererPatch {
    private EntityRendererPatch() {
    }

    // set once the engine turned the player this frame, vanilla's own turn is skipped
    public static boolean turned;

    public static void updateMouseInput(EntityRenderer er, float partialTicks)
    {
        Minecraft mc = Minecraft.getMinecraft();
        mc.mouseHelper.mouseXYChange();
        float f = mc.gameSettings.mouseSensitivity * 0.6F + 0.2F;
        float f1 = f * f * f * 8.0F;
        MouseDeltaEvent mouseDelta = EventBus.post(new MouseDeltaEvent((float)mc.mouseHelper.deltaX, (float)mc.mouseHelper.deltaY, f1, partialTicks));
        float rawDeltaX = (float)mc.mouseHelper.deltaX;
        mc.mouseHelper.deltaX = (int)mouseDelta.deltaX;
        float rawDeltaY = (float)mc.mouseHelper.deltaY;
        mc.mouseHelper.deltaY = (int)mouseDelta.deltaY;
        boolean invertMouse = mc.gameSettings.invertMouse;

        if (mc.tree$cameraOverride != null)
        {
            if (mc.inGameHasFocus)
            {
                int camInvert = invertMouse ? -1 : 1;
                float camDx = rawDeltaX * f1;
                float camDy = rawDeltaY * f1;

                if (mc.gameSettings.smoothCamera)
                {
                    er.smoothCamYaw += camDx;
                    er.smoothCamPitch += camDy;
                    float elapsed = partialTicks - er.smoothCamPartialTicks;
                    er.smoothCamPartialTicks = partialTicks;
                    mc.tree$cameraOverride.setAngles(er.smoothCamFilterX * elapsed, er.smoothCamFilterY * elapsed * (float)camInvert);
                }
                else
                {
                    er.smoothCamYaw = 0.0F;
                    er.smoothCamPitch = 0.0F;
                    mc.tree$cameraOverride.setAngles(camDx, camDy * (float)camInvert);
                }
            }

            if (!mouseDelta.silent)
            {
                return;
            }
        }

        int i = invertMouse ? -1 : 1;

        if (mc.gameSettings.smoothCamera && !mouseDelta.silent)
        {
            float f4 = partialTicks - er.smoothCamPartialTicks;
            mc.thePlayer.setAngles(er.smoothCamFilterX * f4, er.smoothCamFilterY * f4 * (float)i);
        }
        else
        {
            if (!mouseDelta.silent)
            {
                er.smoothCamYaw = 0.0F;
                er.smoothCamPitch = 0.0F;
            }

            float prevYaw = mc.thePlayer.rotationYaw;
            mc.thePlayer.rotationYaw = prevYaw + mouseDelta.deltaX * f1 * 0.15F;
            float prevPitch = mc.thePlayer.rotationPitch;
            float nextPitch = prevPitch - mouseDelta.deltaY * f1 * (float)i * 0.15F;

            if (!me.horse.port.rotation.handler.RotationHandler.INSTANCE.field19)
            {
                nextPitch = MathHelper.clamp_float(nextPitch, -90.0F, 90.0F);
            }

            mc.thePlayer.rotationPitch = nextPitch;
            mc.thePlayer.prevRotationPitch += nextPitch - prevPitch;
            mc.thePlayer.prevRotationYaw += mc.thePlayer.rotationYaw - prevYaw;
        }

        if (mc.gameSettings.smoothCamera)
        {
            er.smoothCamPartialTicks = partialTicks;
        }
    }
}
