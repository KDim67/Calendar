package org.example;

import java.awt.*;

/**
 * Centralized design system constants for the Calendar application.
 * Defines colors, fonts, spacing, and other UI constants for consistent styling.
 */
public class UIConstants {
    
    // Color Palette
    
    // Primary Colors
    public static final Color PRIMARY = new Color(99, 102, 241);
    public static final Color PRIMARY_HOVER = new Color(79, 70, 229);
    public static final Color PRIMARY_PRESSED = new Color(67, 56, 202);
    
    // Secondary Colors
    public static final Color SECONDARY = new Color(139, 92, 246);
    public static final Color SECONDARY_HOVER = new Color(124, 58, 237);
    public static final Color SECONDARY_PRESSED = new Color(109, 40, 217);
    
    // Success/Positive
    public static final Color SUCCESS = new Color(16, 185, 129);
    public static final Color SUCCESS_HOVER = new Color(5, 150, 105);
    
    // Warning/Caution
    public static final Color WARNING = new Color(245, 158, 11);
    public static final Color WARNING_HOVER = new Color(217, 119, 6);
    
    // Neutral Colors
    public static final Color BACKGROUND = new Color(249, 250, 251);
    public static final Color CARD_BACKGROUND = Color.WHITE;
    public static final Color TEXT_PRIMARY = new Color(31, 41, 55);
    public static final Color TEXT_SECONDARY = new Color(107, 114, 128);
    public static final Color BORDER = new Color(229, 231, 235);
    
    // Event Type Colors
    public static final Color EVENT_COLOR = new Color(59, 130, 246);
    public static final Color TASK_COLOR = new Color(236, 72, 153);
    public static final Color APPOINTMENT_COLOR = new Color(34, 197, 94);
    
    // Typography
    
    // Font Families
    public static final String FONT_FAMILY = getSystemFont();
    
    // Font Sizes
    public static final int FONT_SIZE_TITLE = 24;
    public static final int FONT_SIZE_HEADING = 18;
    public static final int FONT_SIZE_BUTTON = 14;
    public static final int FONT_SIZE_BODY = 13;
    public static final int FONT_SIZE_SMALL = 11;
    
    // Font Styles
    public static final Font FONT_TITLE = new Font(FONT_FAMILY, Font.BOLD, FONT_SIZE_TITLE);
    public static final Font FONT_HEADING = new Font(FONT_FAMILY, Font.BOLD, FONT_SIZE_HEADING);
    public static final Font FONT_BUTTON = new Font(FONT_FAMILY, Font.BOLD, FONT_SIZE_BUTTON);
    public static final Font FONT_BODY = new Font(FONT_FAMILY, Font.PLAIN, FONT_SIZE_BODY);
    public static final Font FONT_SMALL = new Font(FONT_FAMILY, Font.PLAIN, FONT_SIZE_SMALL);
    
    // Spacing
    
    public static final int SPACING_UNIT = 8;
    public static final int SPACING_XS = SPACING_UNIT;          // 8px
    public static final int SPACING_SM = SPACING_UNIT * 2;      // 16px
    public static final int SPACING_MD = SPACING_UNIT * 3;      // 24px
    public static final int SPACING_LG = SPACING_UNIT * 4;      // 32px
    public static final int SPACING_XL = SPACING_UNIT * 6;      // 48px
    
    // Border Radius
    
    public static final int RADIUS_SM = 6;
    public static final int RADIUS_MD = 12;
    public static final int RADIUS_LG = 16;
    public static final int RADIUS_FULL = 999;
    
    // Shadows
    
    // Subtle shadow for cards
    public static final Color SHADOW_COLOR = new Color(0, 0, 0, 10);
    public static final Color SHADOW_COLOR_HOVER = new Color(0, 0, 0, 20);
    
    // Button Dimensions
    
    public static final int BUTTON_HEIGHT = 48;
    public static final int BUTTON_WIDTH = 200;
    public static final int BUTTON_ICON_SIZE = 20;
    
    // Animation
    
    public static final int ANIMATION_DURATION = 200; // milliseconds
    
    // Helper Methods
    
    /**
     * Gets the appropriate system font based on the operating system
     */
    private static String getSystemFont() {
        String os = System.getProperty("os.name").toLowerCase();
        if (os.contains("win")) {
            return "Segoe UI";
        } else if (os.contains("mac")) {
            return "SF Pro Display";
        } else {
            return "Sans-Serif";
        }
    }
    
    /**
     * Creates a gradient paint for buttons
     */
    public static GradientPaint createGradient(int x, int y, int width, int height, Color color1, Color color2) {
        return new GradientPaint(x, y, color1, x, y + height, color2);
    }
    
    /**
     * Lightens a color by a percentage (0.0 to 1.0)
     */
    public static Color lighten(Color color, float percentage) {
        int r = Math.min(255, (int)(color.getRed() + (255 - color.getRed()) * percentage));
        int g = Math.min(255, (int)(color.getGreen() + (255 - color.getGreen()) * percentage));
        int b = Math.min(255, (int)(color.getBlue() + (255 - color.getBlue()) * percentage));
        return new Color(r, g, b, color.getAlpha());
    }
    
    /**
     * Darkens a color by a percentage (0.0 to 1.0)
     */
    public static Color darken(Color color, float percentage) {
        int r = Math.max(0, (int)(color.getRed() * (1 - percentage)));
        int g = Math.max(0, (int)(color.getGreen() * (1 - percentage)));
        int b = Math.max(0, (int)(color.getBlue() * (1 - percentage)));
        return new Color(r, g, b, color.getAlpha());
    }
    
    /**
     * Creates a color with alpha transparency
     */
    public static Color withAlpha(Color color, int alpha) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha);
    }
}
