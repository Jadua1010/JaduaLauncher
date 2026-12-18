/*
 * SKCraft Launcher
 * Copyright (C) 2010-2014 Albert Pham <http://www.sk89q.com> and contributors
 * Please see LICENSE.txt for license information.
 */

package com.skcraft.launcher.swing;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * An animated borderless splash screen window that displays a logo and "Launching..." message.
 */
public class SplashScreen extends JWindow {
    private static final Logger log = Logger.getLogger(SplashScreen.class.getName());

    private final AnimatedPanel animatedPanel;

    public SplashScreen() {
        setType(Type.POPUP);

        // Enable transparent rounded window
        setBackground(new Color(0, 0, 0, 0));

        // Create animated content panel
        animatedPanel = new AnimatedPanel();
        setContentPane(animatedPanel);

        // Set window size and center on screen
        setSize(250, 300);
        setLocationRelativeTo(null);

        // Rounded corners
        setShape(new RoundRectangle2D.Double(0, 0, 250, 300, 30, 30));

        // Make window always on top
        setAlwaysOnTop(true);
    }

    @Override
    public void setVisible(boolean visible) {
        super.setVisible(visible);

        if (visible) {
            animatedPanel.startAnimation();
            toFront();
        } else {
            animatedPanel.stopAnimation();
        }
    }

    /**
     * Panel with animation support.
     */
    private static class AnimatedPanel extends JPanel {
        private BufferedImage icon;
        private Timer animationTimer;
        private float logoAlpha = 0f;
        private float textAlpha = 0f;
        private int dotCount = 0;
        private boolean animationRunning = false;

        public AnimatedPanel() {
            setLayout(null);

            // Required for transparent rounded corners
            setOpaque(false);

            // Load icon
            try {
                icon = ImageIO.read(
                        SplashScreen.class.getResourceAsStream("/com/skcraft/launcher/icon.png"));
            } catch (IOException e) {
                log.log(Level.WARNING, "Could not load icon", e);
            }
        }

        public void startAnimation() {
            if (animationRunning) return;
            animationRunning = true;

            animationTimer = new Timer(50, e -> {
                // Fade in logo
                if (logoAlpha < 1f) {
                    logoAlpha = Math.min(1f, logoAlpha + 0.05f);
                }

                // Fade in text after logo
                if (logoAlpha >= 0.5f && textAlpha < 1f) {
                    textAlpha = Math.min(1f, textAlpha + 0.04f);
                }

                // Animate dots
                dotCount = (dotCount + 1) % 12;

                repaint();
            });
            animationTimer.start();
        }

        public void stopAnimation() {
            animationRunning = false;
            if (animationTimer != null) {
                animationTimer.stop();
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2d = (Graphics2D) g.create();

            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BICUBIC);

            // Rounded background
            g2d.setColor(Color.decode("#161e33"));
            g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30);

            int centerX = getWidth() / 2;

            // Draw large logo while preserving aspect ratio
            if (icon != null && logoAlpha > 0) {
                g2d.setComposite(AlphaComposite.getInstance(
                        AlphaComposite.SRC_OVER, logoAlpha));

                int maxWidth = getWidth() - 30;
                int maxHeight = 175;

                double scale = Math.min(
                        (double) maxWidth / icon.getWidth(),
                        (double) maxHeight / icon.getHeight()
                );

                int iconWidth = (int) (icon.getWidth() * scale);
                int iconHeight = (int) (icon.getHeight() * scale);

                int x = (getWidth() - iconWidth) / 2;
                int y = 10;

                g2d.drawImage(
                        icon,
                        x,
                        y,
                        iconWidth,
                        iconHeight,
                        null
                );
            }

            // Draw "Launching..." text
            if (textAlpha > 0) {
                g2d.setComposite(AlphaComposite.getInstance(
                        AlphaComposite.SRC_OVER, textAlpha));

                g2d.setColor(Color.WHITE);
                g2d.setFont(new Font("Futura", Font.ITALIC, 20));

                FontMetrics fm = g2d.getFontMetrics();

                String text = "Launching";
                int textWidth = fm.stringWidth(text);

                int textY = 220;

                g2d.drawString(text,
                        centerX - textWidth / 2,
                        textY);

                g2d.drawString(getAnimatedDots(),
                        centerX - textWidth / 2 + textWidth + 5,
                        textY);
            }

            // Draw spinner
            if (logoAlpha > 0.3f) {
                drawSpinner(g2d, centerX, 255);
            }

            g2d.dispose();
        }

        private String getAnimatedDots() {
            switch (dotCount % 4) {
                case 0:
                    return "";
                case 1:
                    return ".";
                case 2:
                    return "..";
                default:
                    return "...";
            }
        }

        private void drawSpinner(Graphics2D g, int centerX, int centerY) {
            float spinAlpha = Math.min(1f, textAlpha);
            g.setComposite(AlphaComposite.getInstance(
                    AlphaComposite.SRC_OVER, spinAlpha * 0.6f));

            int radius = 15;
            int arcSize = 30;
            float rotation = (dotCount * 30) % 360;

            g.setColor(new Color(100, 150, 255));
            g.setStroke(new BasicStroke(3,
                    BasicStroke.CAP_ROUND,
                    BasicStroke.JOIN_ROUND));

            Graphics2D rotated = (Graphics2D) g.create();
            rotated.rotate(Math.toRadians(rotation), centerX, centerY);
            rotated.drawArc(centerX - radius,
                    centerY - radius,
                    radius * 2,
                    radius * 2,
                    0,
                    arcSize);
            rotated.dispose();
        }
    }
}