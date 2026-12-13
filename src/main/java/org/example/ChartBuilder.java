package org.example;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartUtils;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.data.category.DefaultCategoryDataset;

import java.awt.Color;
import java.io.File;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Строит столбчатую диаграмму среднего возраста по командам.
 */
public class ChartBuilder {

    private Connection connection;

    public ChartBuilder(Connection connection) {
        this.connection = connection;
    }

    /**
     * Берёт данные из БД, строит график и сохраняет его в PNG-файл.
     */
    public void createAverageAgeChart(String fileName) {
        // Средний возраст каждой команды
        String sql =
                "SELECT t.code, AVG(p.age) AS avg_age " +
                        "FROM player p " +
                        "JOIN team t ON p.team_id = t.id " +
                        "GROUP BY t.id, t.code " +
                        "ORDER BY t.code";

        DefaultCategoryDataset dataset = new DefaultCategoryDataset();

        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                dataset.addValue(rs.getDouble("avg_age"), "Средний возраст", rs.getString("code"));
            }

        } catch (SQLException e) {
            System.out.println("Ошибка получения данных для графика: " + e.getMessage());
            return;
        }

        if (dataset.getColumnCount() == 0) {
            System.out.println("Нет данных для построения графика.");
            return;
        }

        // Создаём столбчатую диаграмму
        JFreeChart chart = ChartFactory.createBarChart(
                "Средний возраст игроков по командам",  // заголовок
                "Команда",                              // подпись оси X
                "Возраст (лет)",                        // подпись оси Y
                dataset,
                PlotOrientation.VERTICAL,
                false,   // легенда не нужна
                true,    // подсказки
                false    // ссылки
        );

        // Оформление
        CategoryPlot plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setRangeGridlinePaint(Color.GRAY);

        // Ось Y не от нуля, чтобы различия между командами были видны
        NumberAxis axis = (NumberAxis) plot.getRangeAxis();
        axis.setAutoRangeIncludesZero(false);
        axis.setRange(25, 32);

        BarRenderer renderer = (BarRenderer) plot.getRenderer();
        renderer.setSeriesPaint(0, new Color(52, 120, 200));
        renderer.setDrawBarOutline(false);

        // Сохраняем в файл
        try {
            ChartUtils.saveChartAsPNG(new File(fileName), chart, 900, 600);
            System.out.println();
            System.out.println("График сохранён в файл: " + new File(fileName).getAbsolutePath());
        } catch (Exception e) {
            System.out.println("Ошибка сохранения графика: " + e.getMessage());
        }
    }
}