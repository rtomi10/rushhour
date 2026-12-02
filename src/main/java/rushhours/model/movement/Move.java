package rushhours.model.movement;

import java.util.Objects;

/**
 * A járműlépés kiinduló és célkoordinátáját tárolja.
 *
 * @param from a lépés kiinduló pozíciója
 * @param to   a lépés célpozíciója
 */
public record Move(Position from, Position to) {

  /**
   * Ellenőrzi, hogy mindkét pozíció meg van-e adva.
   *
   * @throws NullPointerException ha valamelyik pozíció null
   */
  public Move {
    Objects.requireNonNull(from, "A kezdőpozíció nem lehet null.");
    Objects.requireNonNull(to, "A célpozíció nem lehet null.");
  }
}