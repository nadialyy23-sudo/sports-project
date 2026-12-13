package org.example;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        // 1. Читаем CSV
        CsvParser parser = new CsvParser();
        List<Player> players = parser.parse("sports.csv");

        if (players.isEmpty()) {
            System.out.println("Нет данных для записи в БД. Проверьте имя файла.");
            return;
        }

        // 2. Создаём БД, сохраняем данные, выполняем запросы и строим график
        DatabaseManager db = new DatabaseManager();
        try {
            db.connect();
            db.createTables();
            db.savePlayers(players);
            System.out.println("Данные успешно сохранены в sports.db");

            QueryService queries = new QueryService(db.getConnection());
            queries.printTallestTeamTop5();
            queries.printTeamByAverages();

            ChartBuilder chartBuilder = new ChartBuilder(db.getConnection());
            chartBuilder.createAverageAgeChart("average_age_chart.png");

        } catch (Exception e) {
            System.out.println("Ошибка работы с БД: " + e.getMessage());
        } finally {
            db.close();
        }
    }
}