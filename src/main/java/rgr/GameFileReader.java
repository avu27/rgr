package rgr;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class GameFileReader {
    private static final Logger logger = Logger.getLogger(GameFileReader.class.getName());

    public List<Game> readGames(Path filePath) {
        logger.log(Level.INFO, "Старт чтения файла: {0} (поток: {1})",
                new Object[]{filePath.getFileName(), Thread.currentThread().getName()});

        List<Game> games = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(
                new FileReader(filePath.toFile(), StandardCharsets.UTF_8))) {
            String line;
            int lineNum = 0;

            while ((line = br.readLine()) != null) {
                lineNum++;
                if (line.isBlank()) {
                    continue;
                }

                String[] parts = line.split(";");
                if (parts.length != 5) {
                    logger.log(Level.WARNING, "Файл {0}, строка {1}: неверное число полей. Пропуск: {2}",
                            new Object[]{filePath.getFileName(), lineNum, line});
                    continue;
                }

                try {
                    String name = parts[0].trim();
                    Game.Genre genre = Game.Genre.valueOf(parts[1].trim().toUpperCase());
                    int minPlayers = Integer.parseInt(parts[2].trim());
                    int maxPlayers = Integer.parseInt(parts[3].trim());
                    double rating = Double.parseDouble(parts[4].trim());


                    games.add(new Game(name, genre, minPlayers, maxPlayers, rating));
                } catch (IllegalArgumentException e) {
                    logger.log(Level.WARNING, "Файл {0}, строка {1}: ошибка данных ({2}). Пропуск: {3}",
                            new Object[]{filePath.getFileName(), lineNum, e.getMessage(), line});
                }
            }
        } catch (IOException e) {
            logger.log(Level.SEVERE, "Критическая ошибка чтения файла: " + filePath, e);
        }

        logger.log(Level.INFO, "Завершено чтение файла: {0}. Загружено игр: {1}",
                new Object[]{filePath.getFileName(), games.size()});
        return games;
    }
}
