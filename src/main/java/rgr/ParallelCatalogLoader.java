package rgr;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ParallelCatalogLoader {
    private static final Logger logger = Logger.getLogger(ParallelCatalogLoader.class.getName());
    private final GameFileReader reader = new GameFileReader();

    public List<Game> loadAllParallel(List<Path> filePaths, int poolSize) {
        logger.log(Level.INFO, "Запуск многопоточной загрузки {0} файлов в пуле из {1} потоков",
                new Object[]{filePaths.size(), poolSize});

        ExecutorService executor = Executors.newFixedThreadPool(poolSize);
        List<Game> combinedCatalog = new ArrayList<>();

        try {
            List<Callable<List<Game>>> tasks = new ArrayList<>();
            for (Path path : filePaths) {
                tasks.add(() -> reader.readGames(path));
            }

            List<Future<List<Game>>> futures = executor.invokeAll(tasks);

            for (Future<List<Game>> future : futures) {
                combinedCatalog.addAll(future.get());
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.log(Level.SEVERE, "Многопоточная загрузка была прервана", e);
        } catch (ExecutionException e) {
            logger.log(Level.SEVERE, "Ошибка выполнения задачи в потоке", e);
        } finally {
            executor.shutdown();
        }

        logger.log(Level.INFO, "Многопоточная загрузка завершена. Всего игр в каталоге: {0}",
                combinedCatalog.size());
        return combinedCatalog;
    }
}
