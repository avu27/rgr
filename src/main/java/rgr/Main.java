package rgr;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;

public class Main {
    public static void main(String[] args) {
        List<Path> files = List.of(
                Paths.get("data", "games_strategy.txt"),
                Paths.get("data", "games_rpg.txt"),
                Paths.get("data", "games_detective.txt")
        );

        ParallelCatalogLoader loader = new ParallelCatalogLoader();
        List<Game> catalog = loader.loadAllParallel(files, 3);

        System.out.println("\nВсего загружено игр из всех файлов: " + catalog.size());
        GameAnalytics analytics = new GameAnalytics(catalog);

        System.out.println("\n1. Игры для компании из 4 человек:");
        for (Game g : analytics.findByPlayerCount(4)) {
            System.out.println(" - " + g);
        }

        System.out.println("\n2. Топ-2 игры в жанре " + Game.Genre.РОЛЕВАЯ + ":");
        for (Game g : analytics.getTopInGenre(Game.Genre.РОЛЕВАЯ, 2)) {
            System.out.println(" - " + g);
        }

        System.out.println("\n3. Статистика по жанрам:");
        for (Map.Entry<Game.Genre, Integer> entry : analytics.getGenreStatistics().entrySet()) {
            System.out.println(" - " + entry.getKey() + ": " + entry.getValue() + " шт.");
        }
    }
}
