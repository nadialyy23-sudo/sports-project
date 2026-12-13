package org.example;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Работа с базой данных SQLite: подключение, создание таблиц, вставка данных.
 */
public class DatabaseManager {

    private static final String DB_URL = "jdbc:sqlite:sports.db";

    private Connection connection;

    // Запоминаем id, чтобы не вставлять одну команду/позицию много раз
    private Map<String, Integer> teamIds = new HashMap<>();
    private Map<String, Integer> positionIds = new HashMap<>();

    /** Открывает соединение с БД (файл sports.db создастся сам). */
    public void connect() throws SQLException {
        connection = DriverManager.getConnection(DB_URL);
    }

    /** Возвращает соединение - оно понадобится для SQL-запросов на шаге 4. */
    public Connection getConnection() {
        return connection;
    }

    /** Закрывает соединение. */
    public void close() {
        try {
            if (connection != null) {
                connection.close();
            }
        } catch (SQLException e) {
            System.out.println("Ошибка при закрытии БД: " + e.getMessage());
        }
    }

    /**
     * Удаляет старые таблицы и создаёт новые по файлу schema.sql.
     */
    public void createTables() throws Exception {
        try (Statement st = connection.createStatement()) {
            // Порядок важен: сначала player, потому что он ссылается на остальные
            st.executeUpdate("DROP TABLE IF EXISTS player");
            st.executeUpdate("DROP TABLE IF EXISTS position");
            st.executeUpdate("DROP TABLE IF EXISTS team");

            // Читаем schema.sql из папки resources
            InputStream is = DatabaseManager.class.getResourceAsStream("/schema.sql");
            if (is == null) {
                throw new Exception("Файл schema.sql не найден в resources");
            }
            String sql = new String(is.readAllBytes(), StandardCharsets.UTF_8);
            is.close();

            // Файл содержит несколько команд, разделённых ';'
            String[] commands = sql.split(";");
            for (String command : commands) {
                if (!command.trim().isEmpty()) {
                    st.execute(command);
                }
            }
        }
        // Перед PRAGMA и новыми запросами очищаем кэши id
        teamIds.clear();
        positionIds.clear();
    }

    /** Возвращает id команды; если такой ещё нет - добавляет её. */
    private int getTeamId(Team team) throws SQLException {
        Integer id = teamIds.get(team.getCode());
        if (id != null) {
            return id;
        }
        String sql = "INSERT INTO team(code) VALUES (?)";
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, team.getCode());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                int newId = keys.getInt(1);
                team.setId(newId);
                teamIds.put(team.getCode(), newId);
                return newId;
            }
        }
    }

    /** Возвращает id позиции; если такой ещё нет - добавляет её. */
    private int getPositionId(Position position) throws SQLException {
        Integer id = positionIds.get(position.getName());
        if (id != null) {
            return id;
        }
        String sql = "INSERT INTO position(name) VALUES (?)";
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, position.getName());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                int newId = keys.getInt(1);
                position.setId(newId);
                positionIds.put(position.getName(), newId);
                return newId;
            }
        }
    }

    /**
     * Сохраняет всех игроков (и их команды и позиции) в БД одной транзакцией.
     */
    public void savePlayers(List<Player> players) throws SQLException {
        String sql = "INSERT INTO player(name, team_id, position_id, height_in, weight_lbs, age) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        connection.setAutoCommit(false);   // начинаем транзакцию
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            for (Player p : players) {
                ps.setString(1, p.getName());
                ps.setInt(2, getTeamId(p.getTeam()));
                ps.setInt(3, getPositionId(p.getPosition()));
                ps.setInt(4, p.getHeightIn());
                ps.setInt(5, p.getWeightLbs());
                ps.setDouble(6, p.getAge());
                ps.executeUpdate();
            }
            connection.commit();           // фиксируем всё сразу
        } catch (SQLException e) {
            connection.rollback();         // при ошибке откатываем
            throw e;
        } finally {
            connection.setAutoCommit(true);
        }
    }
}