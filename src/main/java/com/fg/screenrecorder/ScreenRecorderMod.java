package com.fg.screenrecorder;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.io.File;

public class ScreenRecorderMod implements ClientModInitializer {
    public static final String MOD_ID = "screenrecorder";
    private static final Recorder recorder = new Recorder();
    static ModConfig config;
    private static boolean nWasDown = false;

    public static ModConfig getConfig() { return config; }

    /** 供 Mixin 在整帧渲染结束后调用（含 HUD/GUI/光影合成） */
    public static void captureFrameNow() { recorder.captureFrame(); }

    @Override
    public void onInitializeClient() {
        config = ModConfig.load();

        // 1.1.0: 不再用 WorldRenderEvents.LAST（那时 HUD/UI/光影还没合成）
        // 改由 MinecraftClientMixin 在 render() 尾部抓帧，录到完整画面 + UI

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            // 1.1.0: 不再用 setOverlayMessage 持续显示录制状态条——那会挡视野、被录进视频。
            // 录制状态只在按下 N 的瞬间用聊天栏提示（几秒后自然消失，不录进画面中央）。

            if (client.currentScreen == null) {
                long handle = client.getWindow().getHandle();
                boolean nDown = GLFW.glfwGetKey(handle, GLFW.GLFW_KEY_N) == GLFW.GLFW_PRESS;
                boolean ctrlDown = GLFW.glfwGetKey(handle, GLFW.GLFW_KEY_LEFT_CONTROL) == GLFW.GLFW_PRESS
                                || GLFW.glfwGetKey(handle, GLFW.GLFW_KEY_RIGHT_CONTROL) == GLFW.GLFW_PRESS;

                if (nDown && !nWasDown) {
                    if (ctrlDown) {
                        client.setScreen(new SettingsScreen(null, config));
                    } else {
                        toggleRecording();
                    }
                }
                nWasDown = nDown;
            } else {
                nWasDown = false;
            }
        });
    }

    private void toggleRecording() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (recorder.isRecording()) {
            File file = recorder.stop();
            if (file != null && file.exists()) {
                long sizeKB = file.length() / 1024;
                mc.inGameHud.getChatHud().addMessage(
                    Text.literal("§a[录屏] §f录制结束 §7(" + recorder.getFrameCount()
                        + "帧, " + sizeKB + "KB)§f 已保存: §b" + file.getName())
                );
            } else {
                mc.inGameHud.getChatHud().addMessage(
                    Text.literal("§c[录屏] §f录制结束，但输出文件未找到")
                );
            }
        } else {
            boolean started = recorder.start(config.getTargetHeight(), config.getFps(), config);
            if (started) {
                String audioInfo = "";
                if (config.isRecordAudio()) audioInfo += " 游戏声音";
                if (config.isRecordMic()) audioInfo += " 麦克风";
                if (audioInfo.isEmpty()) audioInfo = " 无音频";
                mc.inGameHud.getChatHud().addMessage(
                    Text.literal("§a[录屏] §f开始录制(含UI) §7(" + config.getResolution()
                        + ", " + config.getFps() + "fps, 原速," + audioInfo + ")§f 保存到 screenshots，按 §bN §f停止")
                );
            } else {
                String err = recorder.getFfmpegError();
                mc.inGameHud.getChatHud().addMessage(
                    Text.literal("§c[录屏] §f启动失败！" + (err.isEmpty() ? "" : err))
                );
                mc.inGameHud.getChatHud().addMessage(
                    Text.literal("§7提示：需要安装 ffmpeg。PC 端直接装 ffmpeg；安卓 Termux 执行 pkg install ffmpeg")
                );
            }
        }
    }
}
