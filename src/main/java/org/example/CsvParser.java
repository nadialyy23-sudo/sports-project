package org.example;

import com.opencsv.CSVReader;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Читает CSV-файл и создаёт список объектов Player.
 */
public class CsvParser {

    // Чтобы одинаковые команды и позиции были одним и тем же объектом
    private Map<String, Team> teams = new HashMap<>();
    private Map<String, Position> positions = new HashMap<>();

    /**
     * Убирает пробелы, кавычки и невидимый символ BOM по краям строки.
     * Пример: ` "BAL"` -> `BAL`
     */
    private String clean(String value) {
        if (value == null) {
            return "";
        }
        value = value.replace("\uFEFF", "");
        value = value.replace("\"", "");
        return value.trim();
    }

    /**
     * Читает файл и возвращает список игроков.
     * Некорректные строки пропускаются.
     */
    public List<Player> parse(String filePath) {
        List<Player> players = new ArrayList<>();
        int lineNumber = 1;   // первая строка файла - заголовок
        int skipped = 0;

        try (InputStream is = CsvParser.class.getResourceAsStream("/" + filePath);
             CSVReader reader = new CSVReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {

            reader.readNext();   // пропускаем заголовок

            String[] row;
            while ((row = reader.readNext()) != null) {
                lineNumber++;
                try {
                    // Ожидаем 6 колонок: Name, Team, Position, Height, Weight, Age
                    if (row.length < 6) {
                        throw new IllegalArgumentException("мало колонок: " + row.length);
                    }

                    String name = clean(row[0]);
                    String teamCode = clean(row[1]);
                    String positionName = clean(row[2]);

                    if (name.isEmpty() || teamCode.isEmpty() || positionName.isEmpty()) {
                        throw new IllegalArgumentException("пустое имя, команда или позиция");
                    }

                    int height = Integer.parseInt(clean(row[3]));
                    int weight = Integer.parseInt(clean(row[4]));
                    double age = Double.parseDouble(clean(row[5]).replace(',', '.'));

                    // Берём существующую команду/позицию или создаём новую
                    Team team = teams.get(teamCode);
                    if (team == null) {
                        team = new Team(teamCode);
                        teams.put(teamCode, team);
                    }
                    Position position = positions.get(positionName);
                    if (position == null) {
                        position = new Position(positionName);
                        positions.put(positionName, position);
                    }

                    players.add(new Player(name, team, position, height, weight, age));

                } catch (NumberFormatException e) {
                    skipped++;
                    System.out.println("Строка " + lineNumber + " пропущена (неверное число): " + e.getMessage());
                } catch (IllegalArgumentException e) {
                    skipped++;
                    System.out.println("Строка " + lineNumber + " пропущена: " + e.getMessage());
                }
            }

        } catch (Exception e) {
            // Ошибка чтения самого файла (нет файла, нет доступа и т.п.)
            System.out.println("Ошибка чтения файла " + filePath + ": " + e.getMessage());
        }

        System.out.println("Прочитано игроков: " + players.size() + ", пропущено строк: " + skipped);
        return players;
    }
}