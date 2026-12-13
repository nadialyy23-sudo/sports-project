package org.example;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Два SQL-запроса из задания (вариант 7).
 */
public class QueryService {

    private Connection connection;

    public QueryService(Connection connection) {
        this.connection = connection;
    }

    /**
     * Запрос 1: команда с самым высоким средним ростом
     * и 5 самых высоких игроков этой команды.
     */
    public void printTallestTeamTop5() {
        // Подзапрос находит id команды с максимальным средним ростом.
        // При равном росте игроков сортируем по весу, затем по имени.
        String sql =
                "SELECT t.code, p.name, pos.name AS position, p.height_in, p.weight_lbs " +
                        "FROM player p " +
                        "JOIN team t ON p.team_id = t.id " +
                        "JOIN position pos ON p.position_id = pos.id " +
                        "WHERE p.team_id = ( " +
                        "    SELECT team_id FROM player " +
                        "    GROUP BY team_id " +
                        "    ORDER BY AVG(height_in) DESC " +
                        "    LIMIT 1 " +
                        ") " +
                        "ORDER BY p.height_in DESC, p.weight_lbs DESC, p.name " +
                        "LIMIT 5";

        System.out.println();
        System.out.println("=== Запрос 1: команда с самым высоким средним ростом ===");

        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            boolean first = true;
            int number = 1;
            while (rs.next()) {
                if (first) {
                    System.out.println("Команда: " + rs.getString("code"));
                    System.out.println("5 самых высоких игроков:");
                    first = false;
                }
                System.out.println(number + ". " + rs.getString("name")
                        + " | " + rs.getString("position")
                        + " | рост: " + rs.getInt("height_in") + " in"
                        + " | вес: " + rs.getInt("weight_lbs") + " lbs");
                number++;
            }
            if (first) {
                System.out.println("Данные не найдены.");
            }

        } catch (SQLException e) {
            System.out.println("Ошибка выполнения запроса 1: " + e.getMessage());
        }
    }

    /**
     * Запрос 2: команда со средним ростом 74-78 in и средним весом 190-210 lbs,
     * у которой самый высокий средний возраст.
     */
    public void printTeamByAverages() {
        String sql =
                "SELECT t.code, " +
                        "       AVG(p.height_in)  AS avg_height, " +
                        "       AVG(p.weight_lbs) AS avg_weight, " +
                        "       AVG(p.age)        AS avg_age " +
                        "FROM player p " +
                        "JOIN team t ON p.team_id = t.id " +
                        "GROUP BY t.id, t.code " +
                        "HAVING AVG(p.height_in)  BETWEEN 74 AND 78 " +
                        "   AND AVG(p.weight_lbs) BETWEEN 190 AND 210 " +
                        "ORDER BY avg_age DESC " +
                        "LIMIT 1";

        System.out.println();
        System.out.println("=== Запрос 2: средний рост 74-78 in, средний вес 190-210 lbs, макс. средний возраст ===");

        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                System.out.println("Команда: " + rs.getString("code"));
                System.out.printf("Средний рост: %.2f in%n", rs.getDouble("avg_height"));
                System.out.printf("Средний вес: %.2f lbs%n", rs.getDouble("avg_weight"));
                System.out.printf("Средний возраст: %.2f лет%n", rs.getDouble("avg_age"));
            } else {
                System.out.println("Подходящих команд не найдено.");
            }

        } catch (SQLException e) {
            System.out.println("Ошибка выполнения запроса 2: " + e.getMessage());
        }
    }
}