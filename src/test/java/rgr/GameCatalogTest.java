package rgr;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class GameCatalogTest {

    @TempDir
    Path tempDir;

    // Тест 1: Проверка доменного правила (minPlayers <= maxPlayers и > 0)
    @Test
    void shouldThrowExceptionWhenPlayerRangeIsInvalid() {
        assertThrows(IllegalArgumentException.class, () ->
                new Game("Ошибка", Game.Genre.СТРАТЕГИЯ, 5, 2, 8.0)
        );
    }

    // Тест 2: Проверка парсера на пропуск битых строк
    @Test
    void shouldSkipBrokenLinesDuringFileParsing() throws IOException {
        Path file = tempDir.resolve("test_games.txt");
        Files.write(file, List.of(
                "Каркассон;СТРАТЕГИЯ;2;5;8.0",
                "БИТАЯ_СТРОКА;ОШИБКА",
                "Мафия;ДЕТЕКТИВНАЯ;6;16;7.5"
        ), StandardCharsets.UTF_8);

        GameFileReader reader = new GameFileReader();
        List<Game> result = reader.readGames(file);

        assertEquals(2, result.size());
    }

    // Тест 3: Проверка подбора игр по числу игроков
    @Test
    void shouldFindGamesMatchingPlayerCount() {
        GameAnalytics analytics = new GameAnalytics(List.of(
                new Game("Каркассон", Game.Genre.СТРАТЕГИЯ, 2, 5, 8.0),
                new Game("Мафия", Game.Genre.ДЕТЕКТИВНАЯ, 6, 16, 7.5)
        ));

        List<Game> forFour = analytics.findByPlayerCount(4);
        assertEquals(1, forFour.size());
        assertEquals("Каркассон", forFour.get(0).getName());
    }

    // Тест 4: Проверка топа по рейтингу в жанре и обрезки по лимиту
    @Test
    void shouldReturnTopRatedGamesInGenre() {
        GameAnalytics analytics = new GameAnalytics(List.of(
                new Game("Игра 1", Game.Genre.РОЛЕВАЯ, 1, 4, 8.5),
                new Game("Игра 2", Game.Genre.РОЛЕВАЯ, 1, 4, 9.5),
                new Game("Игра 3", Game.Genre.РОЛЕВАЯ, 1, 4, 9.0)
        ));

        List<Game> top2 = analytics.getTopInGenre(Game.Genre.РОЛЕВАЯ, 2);
        assertEquals(2, top2.size());
        assertEquals("Игра 2", top2.get(0).getName());
        assertEquals("Игра 3", top2.get(1).getName());
    }

    // Тест 5: Проверка подсчёта статистики по жанрам
    @Test
    void shouldCountGamesPerGenreCorrectly() {
        GameAnalytics analytics = new GameAnalytics(List.of(
                new Game("А", Game.Genre.СТРАТЕГИЯ, 2, 4, 8.0),
                new Game("Б", Game.Genre.СТРАТЕГИЯ, 2, 4, 7.5),
                new Game("В", Game.Genre.ДЕТЕКТИВНАЯ, 3, 6, 7.0)
        ));

        Map<Game.Genre, Integer> stats = analytics.getGenreStatistics();
        assertEquals(2, stats.get(Game.Genre.СТРАТЕГИЯ));
        assertEquals(1, stats.get(Game.Genre.ДЕТЕКТИВНАЯ));
    }

    // Тест 6: Проверка многопоточной загрузки нескольких файлов через ExecutorService.invokeAll
    @Test
    void shouldLoadMultipleFilesInParallel() throws IOException {
        Path file1 = tempDir.resolve("f1.txt");
        Path file2 = tempDir.resolve("f2.txt");
        Files.writeString(file1, "Каркассон;СТРАТЕГИЯ;2;5;8.0\n", StandardCharsets.UTF_8);
        Files.writeString(file2, "Мафия;ДЕТЕКТИВНАЯ;6;16;7.5\n", StandardCharsets.UTF_8);

        ParallelCatalogLoader loader = new ParallelCatalogLoader();
        List<Game> games = loader.loadAllParallel(List.of(file1, file2), 2);

        assertEquals(2, games.size());
    }

    // Тест 7: Проверка парсера на отбраковку строки с несуществующим жанром (enum)
    @Test
    void shouldSkipLinesWithUnknownGenre() throws IOException {
        Path file = tempDir.resolve("bad_genre.txt");
        Files.write(file, List.of(
                "Каркассон;СТРАТЕГИЯ;2;5;8.0",
                "НФС;ГОНКИ;1;2;7.5"
        ), StandardCharsets.UTF_8);

        GameFileReader reader = new GameFileReader();
        List<Game> result = reader.readGames(file);

        assertEquals(1, result.size());
    }

    // Тест 8: Проверка защиты от выхода за границы, если игр меньше лимита топа
    @Test
    void shouldNotFailWhenTopLimitExceedsAvailableGames() {
        GameAnalytics analytics = new GameAnalytics(List.of(
                new Game("Мафия", Game.Genre.ДЕТЕКТИВНАЯ, 6, 16, 7.5)
        ));

        List<Game> top5 = analytics.getTopInGenre(Game.Genre.ДЕТЕКТИВНАЯ, 5);
        assertEquals(1, top5.size());
    }

}

