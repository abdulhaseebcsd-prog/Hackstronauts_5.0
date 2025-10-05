package weatherriskapp;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.File;
import java.util.List;
import java.util.ArrayList;

public class GlobeViewer extends JComponent implements MouseListener, MouseMotionListener {

    public interface Listener { void onSelect(double latitude, double longitude); }
    private final List<Listener> listeners = new ArrayList<>();
    private double yawDeg = 0, pitchDeg = -10;
    private double selectedLat = Double.NaN, selectedLon = Double.NaN;
    private int lastX, lastY;
    private boolean dragging = false;

    /* ------------- visual assets ------------- */
    private static final Color DEEP_SPACE = new Color(5, 5, 25);
    private final StarField stars = new StarField(200);
    private static BufferedImage earthTexture;          // shared across instances
    private static final String TEX_RESOURCE = "/weatherriskapp/2k_earth_daymap.jpg";
    static { loadTexture(); }

    public GlobeViewer() {
        setPreferredSize(new Dimension(420, 420));
        setOpaque(false);
        addMouseListener(this);
        addMouseMotionListener(this);
        setToolTipText("Drag to rotate – click to select coordinates");
    }
    public void addListener(Listener l) { if (l != null) listeners.add(l); }
    public void removeListener(Listener l) { listeners.remove(l); }
    public double getSelectedLatitude()  { return selectedLat; }
    public double getSelectedLongitude() { return selectedLon; }

    public JPanel buildSouthBarWithSelect(JFrame hostFrame) {
        JButton selectBtn = new JButton("Select");
        JLabel info = new JLabel("Click Earth to select", JLabel.LEFT);
        setFont(getFont().deriveFont(Font.BOLD, 12f));
        addListener((lat, lon) -> info.setText(String.format("Lat %.2f°, Lon %.2f°", lat, lon)));
        selectBtn.addActionListener(ev -> {
            if (Double.isNaN(getSelectedLatitude()) || Double.isNaN(getSelectedLongitude())) {
                Toolkit.getDefaultToolkit().beep(); return;
            }
            boolean populatedExisting = false;
            for (Window win : Window.getWindows()) {
                if (win instanceof WeatherAppGUI && win.isShowing()) {
                    WeatherAppGUI existing = (WeatherAppGUI) win;
                    existing.setCoordinates(getSelectedLatitude(), getSelectedLongitude());
                    existing.toFront();
                    existing.requestFocus();
                    populatedExisting = true;
                    break;
                }
            }
            if (!populatedExisting) {
                WeatherAppGUI app = new WeatherAppGUI();
                app.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
                app.setCoordinates(getSelectedLatitude(), getSelectedLongitude());
                app.setVisible(true);
            }
            if (hostFrame != null) {
                hostFrame.getRootPane().putClientProperty("suppressReturnHome", Boolean.TRUE);
                hostFrame.dispose();
            }
            Window w = SwingUtilities.getWindowAncestor(GlobeViewer.this);
            if (w != null) w.dispose();
        });
        JPanel south = new JPanel(new BorderLayout());
        south.add(info, BorderLayout.CENTER);
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        right.add(selectBtn);
        south.add(right, BorderLayout.EAST);
        return south;
    }

    /* ---------------------------------------------------- */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int cx = getWidth()  / 2;
        int cy = getHeight() / 2;
        int r  = Math.min(getWidth(), getHeight()) / 2 - 20;

        /* background */
        g2.setColor(DEEP_SPACE);
        g2.fillRect(0, 0, getWidth(), getHeight());
        stars.paint(g2, getWidth(), getHeight());

        /* atmosphere halo */
        Paint halo = new RadialGradientPaint(cx, cy, r * 1.35f,
                new float[]{0.7f, 1f}, new Color[]{new Color(0,0,0,0), new Color(100,150,255,50)});
        g2.setPaint(halo);
        g2.fillOval(cx - (int)(r*1.35f), cy - (int)(r*1.35f),
                    (int)(r*2.7f), (int)(r*2.7f));

        /* textured earth sphere (rotating by yaw) */
        if (earthTexture != null) {
            int d = 2 * r;
            // Clip to circle
            Shape oldClip = g2.getClip();
            g2.setClip(new Ellipse2D.Double(cx - r, cy - r, d, d));
            // Scale texture to globe size (height = d, width scales accordingly)
            double scale = d / (double) earthTexture.getHeight();
            int scaledW = (int) Math.round(earthTexture.getWidth() * scale);
            int scaledH = d;
            // Shift horizontally based on yaw (wrap-around)
            double yawNorm = (normalizeLonDeg(yawDeg) + 180.0) / 360.0; // 0..1
            int shift = (int) Math.round(yawNorm * scaledW);
            int x0 = cx - r - shift;
            int y0 = cy - r;
            Object oldHint = g2.getRenderingHint(RenderingHints.KEY_INTERPOLATION);
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            // draw two copies for seamless wrap
            g2.drawImage(earthTexture, x0, y0, x0 + scaledW, y0 + scaledH,
                         0, 0, earthTexture.getWidth(), earthTexture.getHeight(), null);
            g2.drawImage(earthTexture, x0 + scaledW, y0, x0 + 2 * scaledW, y0 + scaledH,
                         0, 0, earthTexture.getWidth(), earthTexture.getHeight(), null);
            // restore
            if (oldHint != null) g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, oldHint);
            g2.setClip(oldClip);
            // rim darkening to suggest sphere
            Paint sphereShade = new RadialGradientPaint(
                    new Point(cx - r/4, cy - r/4), r,
                    new float[]{0f, 0.8f, 1f},
                    new Color[]{new Color(255,255,255,20), new Color(0,0,0,40), new Color(0,0,0,120)});
            g2.setPaint(sphereShade);
            g2.fillOval(cx - r, cy - r, d, d);
        } else { // fallback if download failed
            g2.setPaint(new RadialGradientPaint(cx - r/4, cy - r/4, r,
                    new float[]{0f, 1f}, new Color[]{new Color(80,90,120), new Color(10,15,30)}));
            g2.fillOval(cx - r, cy - r, 2*r, 2*r);
        }

        /* specular highlight */
        Paint spec = new RadialGradientPaint(
                new Point(cx - r/3, cy - r/3), r/2,
                new float[]{0f, 1f}, new Color[]{new Color(255,255,255,120), new Color(255,255,255,0)});
        g2.setPaint(spec);
        g2.fillOval(cx - r, cy - r, 2*r, 2*r);

        /* faint graticule */
        g2.setStroke(new BasicStroke(1f));
        g2.setColor(new Color(255,255,255,60));
        for (int lat = -60; lat <= 60; lat += 30) drawParallel(g2, cx, cy, r, lat);
        for (int lon = -150; lon <= 150; lon += 30) drawMeridian(g2, cx, cy, r, lon);
        g2.setColor(new Color(255,255,255,100));
        drawParallel(g2, cx, cy, r, 0);
        drawMeridian(g2, cx, cy, r, 0);

        /* selection marker */
        if (!Double.isNaN(selectedLat) && !Double.isNaN(selectedLon)) {
            Point p = projectOnScreen(selectedLat, selectedLon, cx, cy, r);
            if (p != null) {
                g2.setPaint(new RadialGradientPaint(p.x, p.y, 14,
                        new float[]{0f, 1f}, new Color[]{new Color(255,235,59,200), new Color(255,235,59,0)}));
                g2.fillOval(p.x - 14, p.y - 14, 28, 28);
                g2.setColor(Color.WHITE);
                g2.fillOval(p.x - 5, p.y - 5, 10, 10);
            }
        }

        /* label */
        String label = Double.isNaN(selectedLat) ? "Click Earth to select"
                      : String.format("Lat %.2f°, Lon %.2f°", selectedLat, selectedLon);
        g2.setFont(getFont().deriveFont(Font.BOLD, 14f));
        g2.setColor(new Color(220,220,220));
        int sw = g2.getFontMetrics().stringWidth(label);
        g2.drawString(label, cx - sw/2, cy + r + 28);
        g2.dispose();
    }

    /* ---------------- texture loader ---------------- */
    private static void loadTexture() {
        try {
            java.io.InputStream in = GlobeViewer.class.getResourceAsStream(TEX_RESOURCE);
            if (in != null) {
                earthTexture = ImageIO.read(in);
                in.close();
                return;
            }
        } catch (Exception ignore) { }
        try {
            File f1 = new File("src/weatherriskapp/2k_earth_daymap.jpg");
            if (f1.exists()) { earthTexture = ImageIO.read(f1); return; }
            File f2 = new File("weatherriskapp/2k_earth_daymap.jpg");
            if (f2.exists()) { earthTexture = ImageIO.read(f2); return; }
        } catch (Exception ex) {
            System.err.println("Could not load local Earth texture: " + ex.getMessage());
        }
        earthTexture = null;
    }

    /* ---------------- starfield ---------------- */
    private static class StarField {
        private final int count;
        private final int[] xs, ys, bs;
        StarField(int count) {
            this.count = count;
            this.xs = new int[count];
            this.ys = new int[count];
            this.bs = new int[count];
            java.util.Random rnd = new java.util.Random();
            for (int i = 0; i < count; i++) {
                xs[i] = rnd.nextInt(2000);
                ys[i] = rnd.nextInt(2000);
                bs[i] = 80 + rnd.nextInt(176);
            }
        }
        void paint(Graphics2D g, int w, int h) {
            for (int i = 0; i < count; i++) {
                g.setColor(new Color(bs[i], bs[i], bs[i], 120));
                g.fillRect(xs[i] % w, ys[i] % h, 1, 1);
            }
        }
    }

    /* ---------------- geometry helpers (unchanged) ---------------- */
    private void drawParallel(Graphics2D g2, int cx, int cy, int r, int latDeg) {
        int n = 120;
        int[] xs = new int[n], ys = new int[n]; int c = 0;
        for (int i = 0; i < n; i++) {
            double lon = -180 + i * (360.0 / (n - 1));
            Point p = projectOnScreen(latDeg, lon, cx, cy, r);
            if (p != null) { xs[c] = p.x; ys[c] = p.y; c++; }
        }
        if (c > 1) g2.drawPolyline(xs, ys, c);
    }
    private void drawMeridian(Graphics2D g2, int cx, int cy, int r, int lonDeg) {
        int n = 120;
        int[] xs = new int[n], ys = new int[n]; int c = 0;
        for (int i = 0; i < n; i++) {
            double lat = -90 + i * (180.0 / (n - 1));
            Point p = projectOnScreen(lat, lonDeg, cx, cy, r);
            if (p != null) { xs[c] = p.x; ys[c] = p.y; c++; }
        }
        if (c > 1) g2.drawPolyline(xs, ys, c);
    }
    private Point projectOnScreen(double latDeg, double lonDeg, int cx, int cy, int r) {
        double lat = Math.toRadians(latDeg);
        double lon = Math.toRadians(lonDeg);
        double x = Math.cos(lat) * Math.sin(lon);
        double y = Math.sin(lat);
        double z = Math.cos(lat) * Math.cos(lon);
        double yaw = Math.toRadians(yawDeg);
        double pitch = Math.toRadians(pitchDeg);
        double x1 =  x * Math.cos(yaw) + z * Math.sin(yaw);
        double z1 = -x * Math.sin(yaw) + z * Math.cos(yaw);
        double y2 =  y * Math.cos(pitch) - z1 * Math.sin(pitch);
        double z2 =  y * Math.sin(pitch) + z1 * Math.cos(pitch);
        if (z2 <= 0) return null;
        int sx = cx + (int) Math.round(r * x1);
        int sy = cy - (int) Math.round(r * y2);
        return new Point(sx, sy);
    }
    private double[] screenToLatLon(int sx, int sy) {
        int cx = getWidth() / 2, cy = getHeight() / 2;
        int r = Math.min(getWidth(), getHeight()) / 2 - 20;
        double nx = (sx - cx) / (double) r;
        double ny = (cy - sy) / (double) r;
        double d2 = nx * nx + ny * ny;
        if (d2 > 1.0) return null;
        double nz = Math.sqrt(1.0 - d2);
        double yaw = Math.toRadians(yawDeg);
        double pitch = Math.toRadians(pitchDeg);
        double y1 =  ny * Math.cos(pitch) + nz * Math.sin(pitch);
        double z1 = -ny * Math.sin(pitch) + nz * Math.cos(pitch);
        double x2 =  nx * Math.cos(yaw) - z1 * Math.sin(yaw);
        double z2 =  nx * Math.sin(yaw) + z1 * Math.cos(yaw);
        double lat = Math.asin(clamp(y1, -1, 1));
        double lon = Math.atan2(x2, z2);
        return new double[]{Math.toDegrees(lat), normalizeLonDeg(Math.toDegrees(lon))};
    }
    private static double clamp(double v, double lo, double hi) { return Math.max(lo, Math.min(hi, v)); }
    private static double normalizeLonDeg(double lon) { while (lon < -180) lon += 360; while (lon > 180) lon -= 360; return lon; }

    /* ---------------- mouse logic ---------------- */
    public void mouseClicked(MouseEvent e) {
        double[] latlon = screenToLatLon(e.getX(), e.getY());
        if (latlon != null) {
            selectedLat = latlon[0]; selectedLon = latlon[1];
            repaint();
            for (Listener l : listeners) l.onSelect(selectedLat, selectedLon);
        }
    }
    public void mousePressed(MouseEvent e)  { dragging = true; lastX = e.getX(); lastY = e.getY(); }
    public void mouseReleased(MouseEvent e) { dragging = false; }
    public void mouseEntered(MouseEvent e) { }
    public void mouseExited(MouseEvent e)  { }
    public void mouseDragged(MouseEvent e) {
        if (!dragging) return;
        int dx = e.getX() - lastX;
        int dy = e.getY() - lastY;
        yawDeg   = normalizeLonDeg(yawDeg + dx * 0.6);
        pitchDeg = clamp(pitchDeg - dy * 0.4, -60, 60);
        lastX = e.getX(); lastY = e.getY();
        repaint();
    }
    public void mouseMoved(MouseEvent e) { }

    /* ------------- modal dialog helper ------------- */
    public static double[] showDialog(Component parent) {
        JDialog dlg = new JDialog(SwingUtilities.getWindowAncestor(parent), "Select Location", Dialog.ModalityType.APPLICATION_MODAL);
        GlobeViewer gs = new GlobeViewer();
        JButton ok = new JButton("Use This Location");
        JButton cancel = new JButton("Cancel");
        final double[][] result = new double[1][];
        JLabel label = new JLabel("Click Earth to pick coordinates", JLabel.CENTER);
        gs.addListener((lat, lon) -> label.setText(String.format("Lat %.2f°, Lon %.2f°", lat, lon)));
        ok.addActionListener(e -> {
            if (Double.isNaN(gs.getSelectedLatitude()) || Double.isNaN(gs.getSelectedLongitude())) {
                Toolkit.getDefaultToolkit().beep(); return;
            }
            result[0] = new double[]{gs.getSelectedLatitude(), gs.getSelectedLongitude()};
            dlg.dispose();
        });
        cancel.addActionListener(ev -> { result[0] = null; dlg.dispose(); });
        JPanel south = new JPanel(new BorderLayout(10, 10));
        south.add(label, BorderLayout.CENTER);
        JPanel btn = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btn.add(cancel); btn.add(ok);
        south.add(btn, BorderLayout.SOUTH);
        JPanel content = new JPanel(new BorderLayout(10, 10));
        content.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        content.add(gs, BorderLayout.CENTER);
        content.add(south, BorderLayout.SOUTH);
        dlg.setContentPane(content);
        dlg.pack();
        dlg.setLocationRelativeTo(parent);
        dlg.setVisible(true);
        return result[0];
    }

    /* quick demo */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame f = new JFrame("Globe Selector – Real Earth");
            f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            GlobeViewer gs = new GlobeViewer();
            JLabel info = new JLabel("Pick a point", JLabel.CENTER);
            info.setFont(info.getFont().deriveFont(Font.BOLD, 14f));
            gs.addListener((lat, lon) -> info.setText(String.format("Lat %.2f°, Lon %.2f°", lat, lon)));
            f.add(gs, BorderLayout.CENTER);
            f.add(info, BorderLayout.SOUTH);
            f.setSize(500, 560);
            f.setLocationRelativeTo(null);
            f.setVisible(true);
        });
    }
}