/*
 * SKCraft Launcher
 * Copyright (C) 2010-2014 Albert Pham <http://www.sk89q.com> and contributors
 * Please see LICENSE.txt for license information.
 */

package com.skcraft.launcher.swing;

import com.sun.jna.platform.DesktopWindow;
import com.sun.jna.platform.WindowUtils;
import lombok.extern.java.Log;

import java.util.List;
import java.util.Locale;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;

/**
 * Detects when a Minecraft window appears on screen.
 */
@Log
public class WindowDetector {

    private final Process gameProcess;
    private final CountDownLatch windowFoundLatch;

    public WindowDetector(Process gameProcess) {
        this.gameProcess = gameProcess;
        this.windowFoundLatch = new CountDownLatch(1);
    }

    /**
     * Start monitoring for a Minecraft window.
     * Runs in a background thread.
     */
    public void startDetection() {
        Thread detectionThread = new Thread(() -> {
            try {
                while (gameProcess.isAlive()) {
                    if (isMinecraftWindowVisible()) {
                        log.info("Minecraft window detected!");
                        windowFoundLatch.countDown();
                        return;
                    }
                    Thread.sleep(200);
                }
                log.info("Game process ended before window detection");
                windowFoundLatch.countDown();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                windowFoundLatch.countDown();
            } catch (Exception e) {
                log.log(Level.WARNING, "Error in window detection", e);
                windowFoundLatch.countDown();
            }
        });
        detectionThread.setDaemon(true);
        detectionThread.setName("MinecraftWindowDetector");
        detectionThread.start();
    }

    /**
     * Wait for the Minecraft window to appear.
     *
     * @param timeoutMs timeout in milliseconds
     * @return true if window was detected, false if timeout/error
     */
    public boolean waitForWindow(long timeoutMs) {
        try {
            return windowFoundLatch.await(timeoutMs, TimeUnit.MILLISECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    /**
     * Check if a Minecraft window is currently visible.
     */
    private boolean isMinecraftWindowVisible() {
        try {
            return findMinecraftWindow();
        } catch (RuntimeException | LinkageError e) {
            log.log(Level.WARNING, "Error detecting window", e);
            return false;
        }
    }

    /**
     * Find Minecraft window by enumerating all windows.
     */
    private boolean findMinecraftWindow() {
        List<DesktopWindow> windows = WindowUtils.getAllWindows(true);
        for (DesktopWindow window : windows) {
            String title = window.getTitle();
            if (title == null || title.isEmpty()) {
                continue;
            }

            String normalizedTitle = title.toLowerCase(Locale.ROOT);
            log.fine("Found window: " + normalizedTitle);
            if (normalizedTitle.contains("minecraft")) {
                log.info("Detected Minecraft window: " + title);
                return true;
            }
        }
        return false;
    }
}
