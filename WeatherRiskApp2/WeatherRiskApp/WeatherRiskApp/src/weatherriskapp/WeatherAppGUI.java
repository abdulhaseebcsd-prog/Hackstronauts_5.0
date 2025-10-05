package weatherriskapp;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import javax.swing.Timer;

public class WeatherAppGUI extends JFrame {

    private JTextField latField, lonField, startField, endField;
    private JTextArea resultArea;
    private JButton fetchButton, predictButton;

    private StarPanel starPanel;
    private JPanel inputPanelContainer, resultPanelContainer;
    private JLayeredPane layeredPane;

    public WeatherAppGUI() {
        setTitle("NASA Weather Risk App");
        setSize(900, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        setResizable(false);

        // ---- LAYERED PANE ----
        layeredPane = new JLayeredPane();
        layeredPane.setPreferredSize(new Dimension(900, 650));
        add(layeredPane, BorderLayout.CENTER);

        // ---- STARFIELD BACKGROUND ----
        starPanel = new StarPanel();
        starPanel.setBounds(0, 0, 900, 650);
        layeredPane.add(starPanel, Integer.valueOf(0));
        starPanel.startAnimation();

        // ---- INPUT PANEL CONTAINER (SLIDING) ----
        inputPanelContainer = new JPanel(new GridBagLayout());
        inputPanelContainer.setOpaque(false);
        inputPanelContainer.setBounds(0, -200, 900, 180);
        layeredPane.add(inputPanelContainer, Integer.valueOf(1));

        JPanel inputPanel = createInputPanel();
        inputPanelContainer.add(inputPanel);

        // ---- RESULT PANEL CONTAINER (SLIDING) ----
        resultPanelContainer = new JPanel(new BorderLayout());
        resultPanelContainer.setOpaque(false);
        resultPanelContainer.setBounds(25, 650, 850, 400);
        layeredPane.add(resultPanelContainer, Integer.valueOf(1));

        resultArea = new JTextArea();
        resultArea.setEditable(false);
        resultArea.setFont(new Font("Consolas", Font.PLAIN, 14));
        resultArea.setForeground(Color.WHITE);
        resultArea.setBackground(new Color(0, 0, 30, 200));
        resultArea.setLineWrap(true);
        resultArea.setWrapStyleWord(true);
        resultArea.setBorder(BorderFactory.createLineBorder(Color.CYAN, 2));

        JScrollPane scrollPane = new JScrollPane(resultArea);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        resultPanelContainer.add(scrollPane, BorderLayout.CENTER);

        // ---- BUTTON ACTIONS ----
        fetchButton.addActionListener(e -> fetchWeatherData());
        predictButton.addActionListener(e -> predictFutureWeather());

        // ---- START ANIMATIONS ----
        slidePanelDown(inputPanelContainer, 10, 20);
    }

    public void setCoordinates(double latitude, double longitude) {
        if (latField != null) latField.setText(String.valueOf(latitude));
        if (lonField != null) lonField.setText(String.valueOf(longitude));
    }

    private JPanel createInputPanel() {
        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setOpaque(false);
        inputPanel.setPreferredSize(new Dimension(850, 180));
        inputPanel.setBorder(BorderFactory.createTitledBorder(
                new LineBorder(Color.CYAN, 2),
                "🌌 Enter Coordinates and Dates",
                0, 0,
                new Font("Consolas", Font.BOLD, 16),
                Color.CYAN
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Row 1: Latitude & Longitude
        gbc.gridy = 0;
        gbc.gridx = 0; gbc.weightx = 0; inputPanel.add(createLabel("Latitude:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; latField = createTextField(); inputPanel.add(latField, gbc);
        gbc.gridx = 2; gbc.weightx = 0; inputPanel.add(createLabel("Longitude:"), gbc);
        gbc.gridx = 3; gbc.weightx = 1.0; lonField = createTextField(); inputPanel.add(lonField, gbc);

        // Row 2: Start & End Dates
        gbc.gridy = 1;
        gbc.gridx = 0; gbc.weightx = 0; inputPanel.add(createLabel("Start Date (YYYY-MM-DD):"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; startField = createTextField(); inputPanel.add(startField, gbc);
        gbc.gridx = 2; gbc.weightx = 0; inputPanel.add(createLabel("End Date (YYYY-MM-DD):"), gbc);
        gbc.gridx = 3; gbc.weightx = 1.0; endField = createTextField(); inputPanel.add(endField, gbc);

        // Row 3: Buttons
        gbc.gridy = 2;
        gbc.gridx = 0; gbc.gridwidth = 2; fetchButton = createGlowingButton("Fetch NASA Data"); inputPanel.add(fetchButton, gbc);
        gbc.gridx = 2; gbc.gridwidth = 2; predictButton = createGlowingButton("Predict Future Weather"); inputPanel.add(predictButton, gbc);

        return inputPanel;
    }

    // ---- PANEL SLIDING METHODS ----
    private void slidePanelDown(JPanel panel, int delay, int targetY) {
        Timer t = new Timer(delay, null);
        t.addActionListener(e -> {
            if(panel.getY() < targetY) panel.setLocation(panel.getX(), panel.getY() + 5);
            else ((Timer)e.getSource()).stop();
        });
        t.start();
    }

    private void slidePanelUp(JPanel panel, int delay, int targetY) {
        Timer t = new Timer(delay, null);
        t.addActionListener(e -> {
            if(panel.getY() > targetY) panel.setLocation(panel.getX(), panel.getY() - 5);
            else ((Timer)e.getSource()).stop();
        });
        t.start();
    }

    // ---- LABEL, TEXTFIELD, BUTTON ----
    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(Color.CYAN);
        label.setFont(new Font("Consolas", Font.BOLD, 14));
        return label;
    }

    private JTextField createTextField() {
        JTextField field = new JTextField();
        field.setBackground(new Color(20, 20, 50));
        field.setForeground(Color.WHITE);
        field.setCaretColor(Color.CYAN);
        field.setBorder(BorderFactory.createLineBorder(Color.CYAN, 1));
        return field;
    }

    private JButton createGlowingButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(Color.BLACK);
        button.setForeground(Color.CYAN);
        button.setFont(new Font("Consolas", Font.BOLD, 14));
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

    // ---- FADE-IN TEXT ----
    private void fadeInText(String text) {
        for (char c : text.toCharArray()) {
            try { Thread.sleep(10); } catch(Exception e) {}
            SwingUtilities.invokeLater(() -> resultArea.append(String.valueOf(c)));
        }
        if(resultPanelContainer.getY() >= 650) slidePanelUp(resultPanelContainer, 10, 200);
    }

    // ---- FETCH & PREDICT ----
    private void fetchWeatherData() {
        resultArea.setText("");
        new Thread(() -> fadeInText("Fetching NASA data...\n")).start();
        try {
            double lat = Double.parseDouble(latField.getText());
            double lon = Double.parseDouble(lonField.getText());
            String startDate = startField.getText().trim();
            String endDate = endField.getText().trim();

            String jsonData = ApiClient.getForecastData(lat, lon, startDate, endDate);
            if(jsonData == null){ fadeInText("Failed to fetch NASA data.\n"); return; }

            Map<String, String> summary = DataProcessor.analyzeAllDays(jsonData);
            if(summary.isEmpty()){ fadeInText("No data available.\n"); return; }

            for(Map.Entry<String,String> entry: summary.entrySet())
                fadeInText(entry.getKey()+" → "+entry.getValue()+"\n");

        } catch(Exception ex){ fadeInText("❌ Error: "+ex.getMessage()+"\n"); ex.printStackTrace();}
    }

    private void predictFutureWeather() {
        resultArea.setText("");
        new Thread(() -> fadeInText("Predicting future weather...\n")).start();
        try {
            double lat = Double.parseDouble(latField.getText());
            double lon = Double.parseDouble(lonField.getText());
            String startDate = startField.getText().trim();
            String endDate = endField.getText().trim();

            String jsonData = ApiClient.getForecastData(lat, lon, startDate, endDate);
            ApiClient.ForecastData forecast = ApiClient.parseForecast(jsonData);
            if(forecast == null){ fadeInText("No valid data.\n"); return; }

            Map<String, Double> predictions = DataProcessor.predictFuture(forecast,5);
            fadeInText("🔮 Predicted Future Weather (next 5 days):\n");
            fadeInText("---------------------------------------------------\n");
            for(Map.Entry<String, Double> entry: predictions.entrySet())
                fadeInText(entry.getKey()+": "+String.format("%.2f",entry.getValue())+"\n");

        } catch(Exception ex){ fadeInText("❌ Error: "+ex.getMessage()+"\n"); ex.printStackTrace();}
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new WeatherAppGUI().setVisible(true));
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