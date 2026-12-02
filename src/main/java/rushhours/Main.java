package rushhours;

import rushhours.service.game.launcher.GameLauncher;

/**
 * A program belépési pontja.
 */

public class Main {

  /**
   * Elindítja az alkalmazást.
   *
   * @param args parancssori argumentumok
   */

  public static void main(String[] args) {
    new GameLauncher().start(args);
  }
}