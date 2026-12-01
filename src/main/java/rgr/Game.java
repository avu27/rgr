package rgr;

public class Game {

    public enum Genre {
        СТРАТЕГИЯ, РОЛЕВАЯ, ДЕТЕКТИВНАЯ
    }

    private final String name;
    private final Genre genre;
    private final int minPlayers;
    private final int maxPlayers;
    private final double rating;

    public Game(String name, Genre genre, int minPlayers, int maxPlayers, double rating) {
        if (genre == null) {
            throw new IllegalArgumentException("Жанр не может быть null");
        }
        if (minPlayers <= 0 || maxPlayers < minPlayers) {
            throw new IllegalArgumentException(
                    "Некорректный диапазон игроков: " + minPlayers + "-" + maxPlayers);
        }

        this.name = name;
        this.genre = genre;
        this.minPlayers = minPlayers;
        this.maxPlayers = maxPlayers;
        this.rating = rating;
    }

    public String getName() {
        return name;
    }

    public Genre getGenre() {
        return genre;
    }

    public int getMinPlayers() {
        return minPlayers;
    }

    public int getMaxPlayers() {
        return maxPlayers;
    }

    public double getRating() {
        return rating;
    }

    @Override
    public String toString() {
        return String.format("%s [%s] | Игроки: %d-%d | Рейтинг: %.1f",
                name, genre, minPlayers, maxPlayers, rating);
    }
}
