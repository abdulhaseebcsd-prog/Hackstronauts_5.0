package weatherriskapp;

import javax.swing.*;
import java.awt.*;
import org.jfree.chart.*;
import org.jfree.chart.plot.*;
import org.jfree.data.category.DefaultCategoryDataset;

public class VisualizationPage extends JFrame {

    public VisualizationPage(String[] dates, double[] temps, double[] precipitation) {
        setTitle("Weather Visualization");
        setSize(800, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new GridLayout(2, 1));
        

        // Temperature Line Chart (Avg, Max, Min)
        DefaultCategoryDataset tempDataset = new DefaultCategoryDataset();
        for (int i = 0; i < dates.length; i++) {
            tempDataset.addValue(temps[0], "Avg Temp (°C)", dates[i]);
            tempDataset.addValue(temps[1], "Max Temp (°C)", dates[i]);
            tempDataset.addValue(temps[2], "Min Temp (°C)", dates[i]);
        }

        JFreeChart tempChart = ChartFactory.createLineChart(
                "Temperature Over Days",
                "Date",
                "Temperature (°C)",
                tempDataset,
                PlotOrientation.VERTICAL,
                true, true, false
        );

        ChartPanel tempPanel = new ChartPanel(tempChart);
        add(tempPanel);

        // Precipitation Bar Chart
        DefaultCategoryDataset precipDataset = new DefaultCategoryDataset();
        for (int i = 0; i < dates.length; i++) {
            precipDataset.addValue(precipitation[i], "Precipitation (mm)", dates[i]);
        }

        JFreeChart precipChart = ChartFactory.createBarChart(
                "Precipitation Over Days",
                "Date",
                "Precipitation (mm)",
                precipDataset,
                PlotOrientation.VERTICAL,
                true, true, false
        );

        ChartPanel precipPanel = new ChartPanel(precipChart);
        add(precipPanel);
    }
}
