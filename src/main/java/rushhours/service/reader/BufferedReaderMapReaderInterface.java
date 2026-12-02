package rushhours.service.reader;

import java.util.List;
import rushhours.exception.BufferedReaderMapReaderException;

/**
 * Beépített vagy külső pályafájl sorainak beolvasását írja le.
 */
public interface BufferedReaderMapReaderInterface {

  /**
   * Beolvassa a programba csomagolt alapértelmezett pályát.
   *
   * @return az alapértelmezett pálya szöveges sorai
   * @throws BufferedReaderMapReaderException ha a beépített pálya nem olvasható
   */
  List<String> readMap();

  /**
   * Beolvassa a megadott külső pályafájlt.
   *
   * @param filePath a pályafájl elérési útja
   * @return a külső pálya szöveges sorai
   * @throws BufferedReaderMapReaderException ha az útvonal érvénytelen,
   *                                          a fájl hiányzik vagy nem olvasható
   */
  List<String> readMap(String filePath);
}