package org.example;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

/**
 * Modern styled button component with rounded corners, gradients, and animations.
 * Supports multiple style variants: PRIMARY, SECONDARY, SUCCESS, WARNING, OUTLINE
 */
public class ModernButton extends JButton {
    
    public enum ButtonStyle {
        PRIMARY, SECONDARY, SUCCESS, WARNING, OUTLINE
    }
    
    private ButtonStyle style;
    private boolean isHovered = false;
    private boolean isPressed = false;
    private float scale = 1.0f;
    private Timer animationTimer;
    
    private Color baseColor;
    private Color hoverColor;
    private Color pressedColor;
    
    /**
     * Creates a modern button with the specified text and style
     */
    public ModernButton(String text, ButtonStyle style) {
        super(text);
        this.style = style;
        initializeColors();
        setupButton();
        setupAnimations();
    }
    
    /**
     * Creates a modern button with default PRIMARY style
     */
    public ModernButton(String text) {
        this(text, ButtonStyle.PRIMARY);
    }
    
    /**
     * Initialize colors based on button style
     */
    private void initializeColors() {
        switch (style) {
            case PRIMARY:
                baseColor = UIConstants.PRIMARY;
                hoverColor = UIConstants.PRIMARY_HOVER;
                pressedColor = UIConstants.PRIMARY_PRESSED;
                break;
            case SECONDARY:
                baseColor = UIConstants.SECONDARY;
                hoverColor = UIConstants.SECONDARY_HOVER;
                pressedColor = UIConstants.SECONDARY_PRESSED;
                break;
            case SUCCESS:
                baseColor = UIConstants.SUCCESS;
                hoverColor = UIConstants.SUCCESS_HOVER;
                pressedColor = UIConstants.darken(UIConstants.SUCCESS, 0.2f);
                break;
            case WARNING:
                baseColor = UIConstants.WARNING;
                hoverColor = UIConstants.WARNING_HOVER;
                pressedColor = UIConstants.darken(UIConstants.WARNING, 0.2f);
                break;
            case OUTLINE:
                baseColor = Color.WHITE;
                hoverColor = UIConstants.BACKGROUND;
                pressedColor = UIConstants.BORDER;
                break;
        }
    }
    
    /**
     * Setup button properties
     */
    private void setupButton() {
        setFont(UIConstants.FONT_BUTTON);
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Set preferred size
        setPreferredSize(new Dimension(UIConstants.BUTTON_WIDTH, UIConstants.BUTTON_HEIGHT));
        setMinimumSize(new Dimension(UIConstants.BUTTON_WIDTH, UIConstants.BUTTON_HEIGHT));
        
        // Set text color
        if (style == ButtonStyle.OUTLINE) {
            setForeground(UIConstants.PRIMARY);
        } else {
            setForeground(Color.WHITE);
        }
    }
    
    /**
     * Setup hover and press animations
     */
    private void setupAnimations() {
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                isHovered = true;
                animateScale(1.02f);
                repaint();
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                isHovered = false;
                isPressed = false;
                animateScale(1.0f);
                repaint();
            }
            
            @Override
            public void mousePressed(MouseEvent e) {
                isPressed = true;
                animateScale(0.98f);
                repaint();
            }
            
            @Override
            public void mouseReleased(MouseEvent e) {
                isPressed = false;
                if (isHovered) {
                    animateScale(1.02f);
                } else {
                    animateScale(1.0f);
                }
                repaint();
            }
        });
    }
    
    /**
     * Animate button scale for interactive feedback
     */
    private void animateScale(float targetScale) {
        if (animationTimer != null && animationTimer.isRunning()) {
            animationTimer.stop();
        }
        
        animationTimer = new Timer(10, e -> {
            float diff = targetScale - scale;
            if (Math.abs(diff) < 0.001f) {
                scale = targetScale;
                ((Timer)e.getSource()).stop();
            } else {
                scale += diff * 0.3f;
            }
            repaint();
        });
        animationTimer.start();
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2d = (Graphics2D) g.create();
        
        // Enable anti-aliasing for smooth edges
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        
        int width = getWidth();
        int height = getHeight();
        
        // Apply scale transformation
        if (scale != 1.0f) {
            int scaledWidth = (int)(width * scale);
            int scaledHeight = (int)(height * scale);
            int offsetX = (width - scaledWidth) / 2;
            int offsetY = (height - scaledHeight) / 2;
            
            g2d.translate(offsetX, offsetY);
            width = scaledWidth;
            height = scaledHeight;
        }
        
        // Draw shadow
        if (style != ButtonStyle.OUTLINE && isHovered) {
            g2d.setColor(UIConstants.SHADOW_COLOR_HOVER);
            g2d.fillRoundRect(2, 4, width - 4, height - 4, UIConstants.RADIUS_MD, UIConstants.RADIUS_MD);
        }
        
        // Determine button color based on state
        Color buttonColor;
        if (!isEnabled()) {
            buttonColor = UIConstants.withAlpha(baseColor, 100);
        } else if (isPressed) {
            buttonColor = pressedColor;
        } else if (isHovered) {
            buttonColor = hoverColor;
        } else {
            buttonColor = baseColor;
        }
        
        // Draw button background
        if (style == ButtonStyle.OUTLINE) {
            // Outline style: draw border
            g2d.setColor(buttonColor);
            g2d.fillRoundRect(0, 0, width, height, UIConstants.RADIUS_MD, UIConstants.RADIUS_MD);
            
            g2d.setColor(UIConstants.PRIMARY);
            g2d.setStroke(new BasicStroke(2));
            g2d.drawRoundRect(1, 1, width - 3, height - 3, UIConstants.RADIUS_MD, UIConstants.RADIUS_MD);
        } else {
            // Solid style: gradient background
            GradientPaint gradient = new GradientPaint(
                0, 0, buttonColor,
                0, height, UIConstants.darken(buttonColor, 0.1f)
            );
            g2d.setPaint(gradient);
            g2d.fillRoundRect(0, 0, width, height, UIConstants.RADIUS_MD, UIConstants.RADIUS_MD);
        }
        
        // Draw text
        g2d.setColor(getForeground());
        g2d.setFont(getFont());
        
        FontMetrics fm = g2d.getFontMetrics();
        int textWidth = fm.stringWidth(getText());
        int textHeight = fm.getAscent();
        int textX = (width - textWidth) / 2;
        int textY = (height + textHeight) / 2 - 2;
        
        g2d.drawString(getText(), textX, textY);
        
        g2d.dispose();
    }
    
    @Override
    public Dimension getPreferredSize() {
        return new Dimension(UIConstants.BUTTON_WIDTH, UIConstants.BUTTON_HEIGHT);
    }
    
    /**
     * Set custom width while maintaining standard height
     */
    public void setCustomWidth(int width) {
        setPreferredSize(new Dimension(width, UIConstants.BUTTON_HEIGHT));
        setMinimumSize(new Dimension(width, UIConstants.BUTTON_HEIGHT));
    }
}
