package me.horse.port.mc;

import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Queues;
import com.google.common.collect.Sets;
import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.common.util.concurrent.ListenableFutureTask;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.MinecraftSessionService;
import com.mojang.authlib.properties.Property;
import com.mojang.authlib.properties.PropertyMap;
import com.mojang.authlib.yggdrasil.YggdrasilAuthenticationService;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.Proxy;
import java.net.SocketAddress;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import java.util.concurrent.FutureTask;
import javax.imageio.ImageIO;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.audio.MusicTicker;
import net.minecraft.client.audio.SoundHandler;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.GuiControls;
import net.minecraft.client.gui.GuiGameOver;
import net.minecraft.client.gui.GuiIngame;
import net.minecraft.client.gui.GuiIngameMenu;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.gui.GuiMemoryErrorScreen;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiSleepMP;
import net.minecraft.client.gui.GuiYesNo;
import net.minecraft.client.gui.GuiYesNoCallback;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.gui.achievement.GuiAchievement;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.renderer.InventoryEffectRenderer;
import net.minecraft.client.gui.stream.GuiStreamUnavailable;
import net.minecraft.client.main.GameConfiguration;
import net.minecraft.client.multiplayer.GuiConnecting;
import net.minecraft.client.multiplayer.PlayerControllerMP;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.network.NetHandlerLoginClient;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.client.particle.EffectRenderer;
import net.minecraft.client.renderer.BlockRendererDispatcher;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.chunk.RenderChunk;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.resources.DefaultResourcePack;
import net.minecraft.client.resources.FoliageColorReloadListener;
import net.minecraft.client.resources.GrassColorReloadListener;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.resources.IReloadableResourceManager;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.IResourcePack;
import net.minecraft.client.resources.LanguageManager;
import net.minecraft.client.resources.ResourceIndex;
import net.minecraft.client.resources.ResourcePackRepository;
import net.minecraft.client.resources.SimpleReloadableResourceManager;
import net.minecraft.client.resources.SkinManager;
import net.minecraft.client.resources.data.AnimationMetadataSection;
import net.minecraft.client.resources.data.AnimationMetadataSectionSerializer;
import net.minecraft.client.resources.data.FontMetadataSection;
import net.minecraft.client.resources.data.FontMetadataSectionSerializer;
import net.minecraft.client.resources.data.IMetadataSerializer;
import net.minecraft.client.resources.data.LanguageMetadataSection;
import net.minecraft.client.resources.data.LanguageMetadataSectionSerializer;
import net.minecraft.client.resources.data.PackMetadataSection;
import net.minecraft.client.resources.data.PackMetadataSectionSerializer;
import net.minecraft.client.resources.data.TextureMetadataSection;
import net.minecraft.client.resources.data.TextureMetadataSectionSerializer;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.client.shader.Framebuffer;
import net.minecraft.client.stream.IStream;
import net.minecraft.client.stream.NullStream;
import net.minecraft.client.stream.TwitchStream;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLeashKnot;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.boss.BossStatus;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.entity.item.EntityItemFrame;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.entity.item.EntityPainting;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Bootstrap;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.network.EnumConnectionState;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.handshake.client.C00Handshake;
import net.minecraft.network.login.client.C00PacketLoginStart;
import net.minecraft.network.play.client.C16PacketClientStatus;
import net.minecraft.profiler.IPlayerUsage;
import net.minecraft.profiler.PlayerUsageSnooper;
import net.minecraft.profiler.Profiler;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.stats.AchievementList;
import net.minecraft.stats.IStatStringFormat;
import net.minecraft.stats.StatFileWriter;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.FrameTimer;
import net.minecraft.util.IThreadListener;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MinecraftError;
import net.minecraft.util.MouseHelper;
import net.minecraft.util.MovementInputFromOptions;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.ReportedException;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.ScreenShotHelper;
import net.minecraft.util.Session;
import net.minecraft.util.Timer;
import net.minecraft.util.Util;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.WorldProviderEnd;
import net.minecraft.world.WorldProviderHell;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.chunk.storage.AnvilSaveConverter;
import net.minecraft.world.storage.ISaveFormat;
import net.minecraft.world.storage.ISaveHandler;
import net.minecraft.world.storage.WorldInfo;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.Validate;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.LWJGLException;
import org.lwjgl.Sys;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.ContextCapabilities;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.DisplayMode;
import net.minecraft.network.play.client.C0APacketAnimation;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GLContext;
import org.lwjgl.opengl.OpenGLException;
import org.lwjgl.opengl.PixelFormat;
import org.lwjgl.util.glu.GLU;
import me.horse.port.Engine;
import me.horse.port.bind.KeyboardKey;
import me.horse.port.bind.ScrollKey;
import me.horse.port.event.AttackInputStageEvent;
import me.horse.port.event.CancellableInputActionStageEvent;
import me.horse.port.event.CharacterInputEvent;
import me.horse.port.event.EventBus;
import me.horse.port.event.GameLoopEvent;
import me.horse.port.event.GuiClosedEvent;
import me.horse.port.event.GuiOpenedEvent;
import me.horse.port.event.HudTickStageEvent;
import me.horse.port.event.IngameActionEvent;
import me.horse.port.event.InputAction;
import me.horse.port.event.InputActionStageEvent;
import me.horse.port.event.InputEvent;
import me.horse.port.event.InventoryInputResetEvent;
import me.horse.port.event.InventoryOpenRequestEvent;
import me.horse.port.event.KeyBindingStateEvent;
import me.horse.port.event.KeyBindingUpdateEvent;
import me.horse.port.event.KeyInputEvent;
import me.horse.port.event.MouseButtonInputEvent;
import me.horse.port.event.MouseWheelEvent;
import me.horse.port.event.PostInputEvent;
import me.horse.port.event.PreClientTickEvent;
import me.horse.port.event.ScrollDispatchEvent;
import me.horse.port.event.ServerConnectionAttemptEvent;
import me.horse.port.event.UserInputVerificationEvent;
import me.horse.port.event.WorldResetEvent;
import me.horse.port.game.player.InventoryStateTracker;
import me.horse.port.module.impl.combat.displacement.DisplacementModule;
import me.horse.port.module.impl.player.BlockSwapModule;
import me.horse.port.module.impl.player.fastuse.feature.AutomationFeature;
import me.horse.port.module.impl.player.fastuse.feature.BlockBreakingFeature;
import me.horse.port.module.impl.render.hud.HUDModule;
import me.horse.port.module.util.MouseClick;
import me.horse.port.property.KeybindManager;
import me.horse.port.render.RenderUtil;
import me.horse.port.rotation.handler.RotationHandler;
import me.horse.port.service.util.ServiceUtil;
import net.minecraft.client.Minecraft;

public final class MinecraftPatch {
    private static final org.apache.logging.log4j.Logger LOGGER = org.apache.logging.log4j.LogManager.getLogger();

    public static void sendClickBlockToControllerAt(Minecraft mc, boolean held, MovingObjectPosition hit)
    {
        if (me.horse.hook.CoreClicks.hitBlock(mc)) return;
        if (!held)
        {
            mc.leftClickCounter = 0;
        }

        if (mc.leftClickCounter <= 0 && (hit != null || !mc.thePlayer.isUsingItem()))
        {
            MovingObjectPosition movingobjectposition = hit != null ? hit : mc.objectMouseOver;

            if (held && movingobjectposition != null && movingobjectposition.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK)
            {
                BlockPos blockpos = movingobjectposition.getBlockPos();

                if (mc.theWorld.getBlockState(blockpos).getBlock().getMaterial() != Material.air && mc.playerController.onPlayerDamageBlock(blockpos, movingobjectposition.sideHit))
                {
                    mc.effectRenderer.addBlockHitEffects(blockpos, movingobjectposition.sideHit);
                    mc.thePlayer.swingItem();
                }
            }
            else
            {
                mc.playerController.resetBlockRemoving();
            }
        }
    }

    public static void processMouseClickHelper(Minecraft mc, me.horse.port.module.util.MouseClickHelper helper, boolean actionStage, boolean flag)
    {
        if (helper == null || mc.thePlayer == null)
        {
            return;
        }

        AttackInputStageEvent attackEvent;
        me.horse.port.module.impl.player.breaker.BreakerModule breaker = me.horse.port.module.impl.player.breaker.BreakerModule.INSTANCE;
        me.horse.port.util.anticheat.blocker.BlockerState serverState = me.horse.port.util.anticheat.ServerTracker.INSTANCE != null
                ? me.horse.port.util.anticheat.ServerTracker.INSTANCE.serverState : null;
        boolean onRewound = serverState != null && serverState.antiCheatModel != null
                && serverState.antiCheatModel.serverType == me.horse.port.server.ServerType.REWOUND;
        if (breaker != null && breaker.isEnabled() && !onRewound && breaker.preventInputEnabled.isEnabled() && breaker.tickBreaking())
        {
            attackEvent = new AttackInputStageEvent();
            attackEvent.setCancelled(true);
        }
        else
        {
            attackEvent = EventBus.post(new AttackInputStageEvent());
        }
        boolean allowAttack = !attackEvent.isCancelled();

        while (helper.left.isPressed(true))
        {
            if (allowAttack)
            {
                clickMouse(mc, actionStage);
            }
        }

        if (flag)
        {
            while (helper.right.isPressed(true))
            {
                rightClickMouse(mc, actionStage);
            }

            while (helper.middle.isPressed(true))
            {
                middleClickMouse(mc);
            }
        }
    }

    public static void clickMouse(Minecraft mc, boolean actionStage)
    {
        if (me.horse.hook.CoreClicks.left(mc)) return;
        if (mc.thePlayer != null)
        {
            InputEvent leftInput = new InputEvent(InputAction.LEFT);
            EventBus.post(leftInput);
        }

        if (mc.leftClickCounter <= 0)
        {
            boolean shouldLeftSwing = Engine.mouseClickHelper == null
                    || Engine.mouseClickHelper.left == null
                    || Engine.mouseClickHelper.left.swing
                    || (Engine.mouseClickHelper.left.key != null && Engine.mouseClickHelper.left.key.pressTime >= 1);

            if (shouldLeftSwing)
            {
                mc.thePlayer.swingItem();
            }
            else if (mc.thePlayer.sendQueue != null)
            {
                mc.thePlayer.sendQueue.addToSendQueue(new C0APacketAnimation());
            }

            if (mc.objectMouseOver == null)
            {
                LOGGER.error("Null returned as \'hitResult\', this shouldn\'t happen!");

                if (mc.playerController.isNotCreative())
                {
                    mc.leftClickCounter = 10;
                }
            }
            else
            {
                switch (mc.objectMouseOver.typeOfHit)
                {
                    case ENTITY:
                        mc.playerController.attackEntity(mc.thePlayer, mc.objectMouseOver.entityHit);
                        break;
                    case BLOCK:
                        if (!actionStage)
                        {
                            break;
                        }

                        BlockPos blockpos = mc.objectMouseOver.getBlockPos();

                        if (mc.theWorld.getBlockState(blockpos).getBlock().getMaterial() != Material.air)
                        {
                            mc.playerController.clickBlock(blockpos, mc.objectMouseOver.sideHit);
                            break;
                        }

                    case MISS:
                    default:

                        if (mc.playerController.isNotCreative())
                        {
                            mc.leftClickCounter = 10;
                        }
                }
            }
        }
    }

    public static void rightClickMouse(Minecraft mc, boolean actionStage)
    {
        if (me.horse.hook.CoreClicks.right()) return;
        if (!mc.playerController.getIsHittingBlock() || !actionStage)
        {
            InputEvent rightInput = new InputEvent(InputAction.RIGHT);
            EventBus.post(rightInput);

            mc.rightClickDelayTimer = 4;
            boolean flag = true;
            ItemStack itemstack = mc.thePlayer.inventory.getCurrentItem();

            if (mc.objectMouseOver == null)
            {
                LOGGER.warn("Null returned as \'hitResult\', this shouldn\'t happen!");
            }
            else
            {
                switch (mc.objectMouseOver.typeOfHit)
                {
                    case ENTITY:

                        if (mc.playerController.isPlayerRightClickingOnEntity(mc.thePlayer, mc.objectMouseOver.entityHit, mc.objectMouseOver))
                        {
                            flag = false;
                        }
                        else if (mc.playerController.interactWithEntitySendPacket(mc.thePlayer, mc.objectMouseOver.entityHit))
                        {
                            flag = false;
                        }

                        break;
                    case BLOCK:
                        BlockPos blockpos = mc.objectMouseOver.getBlockPos();

                        if (mc.theWorld.getBlockState(blockpos).getBlock().getMaterial() != Material.air)
                        {
                            int i = itemstack != null ? itemstack.stackSize : 0;
                            boolean shouldRightSwing = Engine.mouseClickHelper == null
                                    || Engine.mouseClickHelper.right == null
                                    || Engine.mouseClickHelper.right.swing
                                    || (Engine.mouseClickHelper.right.key != null && Engine.mouseClickHelper.right.key.pressTime >= 1);

                            if (mc.playerController.onPlayerRightClick(mc.thePlayer, mc.theWorld, itemstack, blockpos, mc.objectMouseOver.sideHit, mc.objectMouseOver.hitVec))
                            {
                                flag = false;
                                if (shouldRightSwing)
                                {
                                    mc.thePlayer.swingItem();
                                }
                                else if (mc.thePlayer.sendQueue != null)
                                {
                                    mc.thePlayer.sendQueue.addToSendQueue(new C0APacketAnimation());
                                }
                            }

                            if (itemstack == null)
                            {
                                return;
                            }

                            if (itemstack.stackSize == 0)
                            {
                                mc.thePlayer.inventory.mainInventory[Mc.heldSlot(mc.thePlayer.inventory)] = null;
                            }
                            else if (shouldRightSwing && (itemstack.stackSize != i || mc.playerController.isInCreativeMode()))
                            {
                                mc.entityRenderer.itemRenderer.resetEquippedProgress();
                            }
                        }
                }
            }

            if (flag)
            {
                ItemStack itemstack1 = mc.thePlayer.inventory.getCurrentItem();

                if (itemstack1 != null && mc.playerController.sendUseItem(mc.thePlayer, mc.theWorld, itemstack1))
                {
                    mc.entityRenderer.itemRenderer.resetEquippedProgress2();
                }
            }
        }
    }

    public static void middleClickMouse(Minecraft mc)
    {
        if (mc.objectMouseOver != null)
        {
            boolean flag = mc.thePlayer.capabilities.isCreativeMode;
            int i = 0;
            boolean flag1 = false;
            TileEntity tileentity = null;
            Item item;

            if (mc.objectMouseOver.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK)
            {
                BlockPos blockpos = mc.objectMouseOver.getBlockPos();
                Block block = mc.theWorld.getBlockState(blockpos).getBlock();

                if (block.getMaterial() == Material.air)
                {
                    return;
                }

                item = block.getItem(mc.theWorld, blockpos);

                if (item == null)
                {
                    return;
                }

                if (flag && GuiScreen.isCtrlKeyDown())
                {
                    tileentity = mc.theWorld.getTileEntity(blockpos);
                }

                Block block1 = item instanceof ItemBlock && !block.isFlowerPot() ? Block.getBlockFromItem(item) : block;
                i = block1.getDamageValue(mc.theWorld, blockpos);
                flag1 = item.getHasSubtypes();
            }
            else
            {
                if (mc.objectMouseOver.typeOfHit != MovingObjectPosition.MovingObjectType.ENTITY || mc.objectMouseOver.entityHit == null || !flag)
                {
                    return;
                }

                if (mc.objectMouseOver.entityHit instanceof EntityPainting)
                {
                    item = Items.painting;
                }
                else if (mc.objectMouseOver.entityHit instanceof EntityLeashKnot)
                {
                    item = Items.lead;
                }
                else if (mc.objectMouseOver.entityHit instanceof EntityItemFrame)
                {
                    EntityItemFrame entityitemframe = (EntityItemFrame)mc.objectMouseOver.entityHit;
                    ItemStack itemstack = entityitemframe.getDisplayedItem();

                    if (itemstack == null)
                    {
                        item = Items.item_frame;
                    }
                    else
                    {
                        item = itemstack.getItem();
                        i = itemstack.getMetadata();
                        flag1 = true;
                    }
                }
                else if (mc.objectMouseOver.entityHit instanceof EntityMinecart)
                {
                    EntityMinecart entityminecart = (EntityMinecart)mc.objectMouseOver.entityHit;

                    switch (entityminecart.getMinecartType())
                    {
                        case FURNACE:
                            item = Items.furnace_minecart;
                            break;
                        case CHEST:
                            item = Items.chest_minecart;
                            break;
                        case TNT:
                            item = Items.tnt_minecart;
                            break;
                        case HOPPER:
                            item = Items.hopper_minecart;
                            break;
                        case COMMAND_BLOCK:
                            item = Items.command_block_minecart;
                            break;
                        default:
                            item = Items.minecart;
                    }
                }
                else if (mc.objectMouseOver.entityHit instanceof EntityBoat)
                {
                    item = Items.boat;
                }
                else if (mc.objectMouseOver.entityHit instanceof EntityArmorStand)
                {
                    item = Items.armor_stand;
                }
                else
                {
                    item = Items.spawn_egg;
                    i = EntityList.getEntityID(mc.objectMouseOver.entityHit);
                    flag1 = true;

                    if (!EntityList.entityEggs.containsKey(Integer.valueOf(i)))
                    {
                        return;
                    }
                }
            }

            InventoryPlayer inventoryplayer = mc.thePlayer.inventory;

            if (tileentity == null)
            {
                inventoryplayer.setCurrentItem(item, i, flag1, flag);
            }
            else
            {
                ItemStack itemstack1 = mc.pickBlockWithNBT(item, i, tileentity);
                inventoryplayer.setInventorySlotContents(inventoryplayer.currentItem, itemstack1);
            }

            if (flag)
            {
                int j = mc.thePlayer.inventoryContainer.inventorySlots.size() - 9 + inventoryplayer.currentItem;
                mc.playerController.sendSlotPacket(inventoryplayer.getStackInSlot(inventoryplayer.currentItem), j);
            }
        }
    }
}
