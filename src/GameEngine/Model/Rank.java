package GameEngine.Model;

/**
 * Enumeration for player rank. To be calculated/displayed at the end of the game based on player
 * score
 */
public enum Rank {
  BEGINNER(0, 250, "Beginner"),
  NOVICE(251, 500, "Novice"),
  GRADUATE(501, 1000, "Graduate"),
  EXPERT(1001, 2000, "Expert"),
  MASTER(2001, 2999, "Master"),
  LEGEND(3000, 50000, "Legend");

  private final String text;
  private final int min;
  private final int max;

  /**
   * Rank enum constructor.
   *
   * @param min  - Minimum threshold for given rank
   * @param max  - Maximum threshold for given rank
   * @param text - Text displayed for given rank
   */
  Rank(int min, int max, String text) {
    this.text = text;
    this.min = min;
    this.max = max;
  }

  /**
   * Returns the player's rank by calculating it from a given score.
   *
   * @param score - Player's current score
   * @return - Associated rank
   */
  public static Rank rankFromScore(int score) {
    for (Rank rank : Rank.values()) {
      if (rank.min <= score && rank.max >= score) {
        return rank;
      }
    }
    return BEGINNER;
  }

  /**
   * Returns the textual description of the score.
   *
   * @return the text description.
   */
  public String getText() {
    return text;
  }

}
