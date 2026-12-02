package rushhours.service.parser;

import java.util.List;
import rushhours.exception.MapParserException;
import rushhours.model.board.Board;


/**
 * A pályasorok ellenőrzését és táblává alakítását írja le.
 */
public interface MapParserInterface {

  /**
   * Ellenőrzi a pályasorok formátumát.
   *
   * @param mapLines a pálya szöveges sorai
   * @throws MapParserException ha a pálya formátuma érvénytelen
   */
  void validateMap(List<String> mapLines);

  /**
   * A pályasorokból játéktáblát készít.
   *
   * @param mapLines a pálya szöveges sorai
   * @return a létrehozott tábla
   * @throws MapParserException ha a pálya érvénytelen vagy nem értelmezhető
   */
  Board parseMap(List<String> mapLines);
}