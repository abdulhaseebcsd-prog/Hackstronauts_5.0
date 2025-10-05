package weatherriskapp;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Random;
import javax.imageio.ImageIO;

public class AuroraIngress extends JFrame {

    private JButton weatherButton, globeButton;
    private StarPanel starPanel;
    private JLayeredPane layeredPane;

    private JLabel titleLabel, subtitleLabel;

    // NASA Logo Animation
    private BufferedImage nasaLogo;
    private float logoAlpha = 0f;
    private double logoAngle = 0;
    private boolean logoPulseIncreasing = true;
    private Timer logoTimer;

    public AuroraIngress() {
        setTitle("Will it Rain on My Parade - Home");
        setSize(900, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        setResizable(false);

        // Load NASA logo
        try {
            nasaLogo = ImageIO.read(new File("nasa_logo.png"));
        } catch (Exception e) {
            System.out.println("NASA logo not found. Using text fallback.");
            nasaLogo = null;
        }

        // ---- LAYERED PANE ----
        layeredPane = new JLayeredPane();
        layeredPane.setPreferredSize(new Dimension(900, 650));
        add(layeredPane, BorderLayout.CENTER);

        // ---- STARFIELD BACKGROUND ----
        starPanel = new StarPanel();
        starPanel.setBounds(0, 0, 900, 650);
        layeredPane.add(starPanel, Integer.valueOf(0));
        starPanel.startAnimation();

        // ---- NASA LOGO PANEL ----
        JPanel logoPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int cx = getWidth() / 2;
                int cy = getHeight() / 2;

                AffineTransform at = new AffineTransform();
                at.translate(cx, cy);
                at.rotate(Math.toRadians(logoAngle));
                at.translate(-100, -100); // adjust for logo size

                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, logoAlpha));

                if (nasaLogo != null)
                    g2.drawImage(nasaLogo, at, null);
                else {
                    Font font = new Font("Orbitron", Font.BOLD, 80);
                    g2.setFont(font);
                    g2.setColor(new Color(0, 200, 255, (int) (logoAlpha * 255)));
                    String text = "NASA";
                    FontMetrics fm = g2.getFontMetrics(font);
                    int sw = fm.stringWidth(text);
                    int ascent = fm.getAscent();
                    int descent = fm.getDescent();
                    int x = cx - sw / 2;
                    int y = cy + (ascent - descent) / 2;
                    g2.drawString(text, x, y);
                }
            }
        };
        logoPanel.setOpaque(false);
        logoPanel.setBounds(0, 0, 900, 650);
        layeredPane.add(logoPanel, Integer.valueOf(1));

        // Start NASA logo animation
        logoTimer = new Timer(40, e -> {
            logoAngle += 0.3;
            if (logoPulseIncreasing) logoAlpha += 0.01f;
            else logoAlpha -= 0.01f;
            if (logoAlpha >= 1f) logoPulseIncreasing = false;
            if (logoAlpha <= 0.3f) logoPulseIncreasing = true;
            logoPanel.repaint();
        });
        logoTimer.start();

        // ---- TITLE LABEL ----
        titleLabel = new JLabel("Will it Rain on My Parade");
        titleLabel.setFont(new Font("Consolas", Font.BOLD, 48));
        titleLabel.setForeground(new Color(0, 255, 255, 0)); // fully transparent initially
        titleLabel.setBounds(0, 50, 900, 60);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        layeredPane.add(titleLabel, Integer.valueOf(2));

        // ---- SUBTITLE LABEL ----
        subtitleLabel = new JLabel("Check the weather and explore the globe");
        subtitleLabel.setFont(new Font("Consolas", Font.PLAIN, 24));
        subtitleLabel.setForeground(new Color(0, 255, 255, 0));
        subtitleLabel.setBounds(0, 650, 900, 40); // start off-screen
        subtitleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        layeredPane.add(subtitleLabel, Integer.valueOf(2));

        // ---- BUTTONS PANEL ----
        JPanel buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);
        buttonPanel.setLayout(new GridBagLayout());
        buttonPanel.setBounds(0, 650, 900, 200); // start off-screen
        layeredPane.add(buttonPanel, Integer.valueOf(2));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(20, 20, 20, 20);

        // Weather App Button
        gbc.gridx = 0;
        weatherButton = createGlowingButton("Weather Prediction App");
        weatherButton.setPreferredSize(new Dimension(250, 80));
        buttonPanel.add(weatherButton, gbc);

        // Globe Viewer Button
        gbc.gridx = 1;
        globeButton = createGlowingButton("Globe Viewer");
        globeButton.setPreferredSize(new Dimension(250, 80));
        buttonPanel.add(globeButton, gbc);

        // ---- BUTTON ACTIONS ----
        weatherButton.addActionListener(e -> {
            new WeatherAppGUI().setVisible(true);
            dispose();
        });

        globeButton.addActionListener(e -> {
            // new GlobeViewer().setVisible(true);
            dispose();
        });

        // ---- SHOW NASA FIRST, THEN OPEN HomePage ----
        new Timer(5000, e -> {
            logoTimer.stop();
            ((Timer) e.getSource()).stop();
            SwingUtilities.invokeLater(() -> {
                new HomePage().setVisible(true);
                dispose();
            });
        }).start();
    }

    // ---- CREATE GLOWING BUTTON ----
    private JButton createGlowingButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(Color.BLACK);
        button.setForeground(Color.CYAN);
        button.setFont(new Font("Consolas", Font.BOLD, 18));
        button.setBorder(BorderFactory.createLineBorder(Color.CYAN, 2));
        button.setFocusPainted(false);

        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                button.setBackground(Color.CYAN);
                button.setForeground(Color.BLACK);
                button.setBorder(BorderFactory.createLineBorder(Color.WHITE, 2));
            }
            public void mouseExited(MouseEvent e) {
                button.setBackground(Color.BLACK);
                button.setForeground(Color.CYAN);
                button.setBorder(BorderFactory.createLineBorder(Color.CYAN, 2));
            }
        });
        return button;
    }

    // ---- FADE IN LABEL ----
    private void fadeInLabel(JLabel label, int delay, Runnable onComplete) {
        Timer timer = new Timer(delay, null);
        final int[] alpha = {0};
        timer.addActionListener(e -> {
            if(alpha[0] < 255) {
                alpha[0] += 5;
                label.setForeground(new Color(0, 255, 255, Math.min(alpha[0], 255)));
            } else {
                ((Timer)e.getSource()).stop();
                if(onComplete != null) onComplete.run();
            }
        });
        timer.start();
    }

    // ---- SLIDE IN SUBTITLE + FADE ----
    private void slideInSubtitle(JLabel label, int startY, int targetY, int delay, JPanel buttonsPanel) {
        label.setBounds(0, startY, 900, 40);
        Timer timer = new Timer(delay, null);
        final int[] alpha = {0};
        timer.addActionListener(e -> {
            int currentY = label.getY();
            if (currentY > targetY) {
                label.setLocation(0, currentY - 5);
                alpha[0] = Math.min(alpha[0] + 5, 255);
                label.setForeground(new Color(0, 255, 255, alpha[0]));
            } else {
                label.setLocation(0, targetY);
                label.setForeground(new Color(0, 255, 255, 255));
                ((Timer)e.getSource()).stop();

                // Slide up buttons after subtitle animation
                if(buttonsPanel != null) slideUpPanel(buttonsPanel, 300, 10);
            }
        });
        timer.start();
    }

    // ---- SLIDE UP PANEL (BUTTONS) + POP EFFECT ----
    private void slideUpPanel(JPanel panel, int targetY, int delay) {
        Timer timer = new Timer(delay, null);
        timer.addActionListener(e -> {
            if (panel.getY() > targetY) {
                panel.setLocation(panel.getX(), panel.getY() - 5);
            } else {
                panel.setLocation(panel.getX(), targetY);
                ((Timer)e.getSource()).stop();

                // Pop effect for each button
                for(Component c : panel.getComponents()) {
                    if(c instanceof JButton) popButton((JButton)c, 120, 20);
                }
            }
        });
        timer.start();
    }

    // ---- POP BUTTON ----
    private void popButton(JButton button, int maxScale, int delay) {
        Timer timer = new Timer(delay, null);
        final int[] step = {0};
        final int steps = 10; // number of steps for the pop
        timer.addActionListener(e -> {
            double scale;
            if(step[0] <= steps/2) {
                scale = 1 + 0.05 * step[0]; // grow
            } else {
                scale = 1 + 0.05 * (steps - step[0]); // shrink
            }
            button.setFont(button.getFont().deriveFont((float)(18*scale)));
            step[0]++;
            if(step[0] > steps) ((Timer)e.getSource()).stop();
        });
        timer.start();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AuroraIngress().setVisible(true));
    }

    // ---- STARFIELD + METEORS ----
    class StarPanel extends JPanel {
        private Star[] stars;
        private Meteor[] meteors;
        private Timer timer;
        private Random rand = new Random();

        public StarPanel() {
            setBackground(Color.BLACK);
            stars = new Star[250];
            meteors = new Meteor[5];
            for(int i=0;i<stars.length;i++) stars[i]=new Star(rand.nextInt(900),rand.nextInt(650),rand.nextInt(2)+1);
            for(int i=0;i<meteors.length;i++) meteors[i]=new Meteor(rand.nextInt(900),rand.nextInt(650),rand.nextInt(4)+2,rand.nextInt(3)+1);
        }

        public void startAnimation() {
            timer = new Timer(30,e->{
                for(Star s:stars){ s.x-=s.speed; if(s.x<0)s.x=getWidth(); s.size=rand.nextInt(2)+1; }
                for(Meteor m:meteors){ m.x-=m.speed; m.y+=m.speed/2; if(m.x<0||m.y>getHeight()){ m.x=rand.nextInt(900); m.y=rand.nextInt(300); } }
                repaint();
            });
            timer.start();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            g.setColor(Color.WHITE);
            for(Star s:stars) g.fillOval(s.x,s.y,s.size,s.size);
            g.setColor(Color.ORANGE);
            for(Meteor m:meteors) g.fillRect(m.x,m.y,m.width,m.height);
        }

        class Star{ int x,y,size,speed; Star(int x,int y,int speed){this.x=x;this.y=y;this.size=speed;this.speed=speed;} }
        class Meteor{ int x,y,width,height,speed; Meteor(int x,int y,int w,int s){this.x=x;this.y=y;this.width=w;this.height=1;this.speed=s;} }
    }
}