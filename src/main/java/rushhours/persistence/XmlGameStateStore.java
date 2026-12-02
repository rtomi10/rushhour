package rushhours.persistence;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;
import org.xml.sax.ErrorHandler;
import org.xml.sax.SAXParseException;
import rushhours.exception.XmlGameStateStoreException;
import rushhours.model.board.Board;
import rushhours.model.board.Exit;
import rushhours.model.board.ExitEnum;
import rushhours.model.movement.Orientation;
import rushhours.model.movement.Position;
import rushhours.model.vehicle.Vehicle;

/**
 * XML-fájlba menti és onnan visszatölti a játékállást.
 */
public final class XmlGameStateStore
        implements XmlGameStateStoreInterface {

  private static final String ROOT_ELEMENT = "gameState";
  private static final String FORMAT_VERSION = "1";

  /**
   * XML-fájlba menti a megadott táblát.
   *
   * @param board a mentendő játéktábla
   * @param filePath az XML-fájl útvonala
   * @throws XmlGameStateStoreException ha a mentés nem sikerül
   */
  @Override
  public void save(Board board, Path filePath) {
    if (board == null || filePath == null) {
      throw new XmlGameStateStoreException(
              "A tábla és a fájl útvonala nem lehet null."
      );
    }

    try {
      Document document = createDocumentBuilder().newDocument();
      Element root = document.createElement(ROOT_ELEMENT);
      root.setAttribute("version", FORMAT_VERSION);
      root.setAttribute("rows", String.valueOf(board.getRows()));
      root.setAttribute("columns", String.valueOf(board.getColumns()));

      if (board.hasExited('A')) {
        root.setAttribute("exitedVehicleId", "A");
      } else if (board.hasExited('B')) {
        root.setAttribute("exitedVehicleId", "B");
      }

      document.appendChild(root);
      appendExits(document, root, board.getExits());
      appendVehicles(document, root, board.getVehicles());

      TransformerFactory transformerFactory =
              TransformerFactory.newInstance();
      transformerFactory.setFeature(
              XMLConstants.FEATURE_SECURE_PROCESSING,
              true
      );

      Transformer transformer = transformerFactory.newTransformer();
      transformer.setOutputProperty(OutputKeys.ENCODING, "UTF-8");
      transformer.setOutputProperty(OutputKeys.INDENT, "yes");

      try (OutputStream output = Files.newOutputStream(filePath)) {
        transformer.transform(
                new DOMSource(document),
                new StreamResult(output)
        );
      }
    } catch (ParserConfigurationException
             | TransformerException
             | IOException exception) {
      throw new XmlGameStateStoreException(
              "Nem sikerült XML-fájlba menteni a játékállást.",
              exception
      );
    }
  }

  /**
   * Betölti és ellenőrzi az XML-ben tárolt játékállást.
   *
   * @param filePath az XML-fájl útvonala
   * @return a visszatöltött játéktábla
   * @throws XmlGameStateStoreException ha a fájl vagy az XML hibás
   */
  @Override
  public Board load(Path filePath) {
    if (filePath == null) {
      throw new XmlGameStateStoreException(
              "Az XML-fájl útvonala nem lehet null."
      );
    }

    try (InputStream input = Files.newInputStream(filePath)) {
      Document document = createDocumentBuilder().parse(input);
      Element root = document.getDocumentElement();

      if (root == null || !ROOT_ELEMENT.equals(root.getTagName())) {
        throw new XmlGameStateStoreException(
                "Az XML gyökéreleme nem gameState."
        );
      }

      if (!FORMAT_VERSION.equals(getRequiredAttribute(root, "version"))) {
        throw new XmlGameStateStoreException(
                "Az XML formátumverziója nem támogatott."
        );
      }

      int rows = parseIntegerAttribute(root, "rows");
      int columns = parseIntegerAttribute(root, "columns");
      Character exitedVehicleId = readExitedVehicleId(root);

      Element exitsElement = getRequiredChild(root, "exits");
      Element vehiclesElement = getRequiredChild(root, "vehicles");

      List<Exit> exits = readExits(exitsElement);
      List<Vehicle> vehicles = readVehicles(vehiclesElement);

      return new Board(
              rows,
              columns,
              vehicles,
              exits,
              exitedVehicleId
      );
    } catch (XmlGameStateStoreException exception) {
      throw exception;
    } catch (ParserConfigurationException
             | SAXException
             | IOException
             | RuntimeException exception) {
      throw new XmlGameStateStoreException(
              "Nem sikerült betölteni vagy ellenőrizni az XML-játékállást.",
              exception
      );
    }
  }

  /**
   * Létrehozza az XML-beolvasáshoz szükséges, külső entitásokat tiltó olvasót.
   *
   * @return biztonságosan beállított XML-olvasó
   * @throws ParserConfigurationException ha az olvasó nem állítható be
   */
  private DocumentBuilder createDocumentBuilder()
          throws ParserConfigurationException {
    DocumentBuilderFactory factory =
            DocumentBuilderFactory.newInstance();

    factory.setFeature(
            XMLConstants.FEATURE_SECURE_PROCESSING,
            true
    );
    factory.setFeature(
            "http://apache.org/xml/features/disallow-doctype-decl",
            true
    );
    factory.setFeature(
            "http://xml.org/sax/features/external-general-entities",
            false
    );
    factory.setFeature(
            "http://xml.org/sax/features/external-parameter-entities",
            false
    );
    factory.setXIncludeAware(false);
    factory.setExpandEntityReferences(false);

    DocumentBuilder builder = factory.newDocumentBuilder();
    builder.setErrorHandler(new ErrorHandler() {
      @Override
      public void warning(SAXParseException exception) throws SAXException {
        throw exception;
      }

      @Override
      public void error(SAXParseException exception) throws SAXException {
        throw exception;
      }

      @Override
      public void fatalError(SAXParseException exception) throws SAXException {
        throw exception;
      }
    });

    return builder;
  }

  /**
   * Hozzáadja a kijáratokat az XML dokumentumhoz.
   */
  private void appendExits(
          Document document,
          Element root,
          List<Exit> exits
  ) {
    Element exitsElement = document.createElement("exits");
    root.appendChild(exitsElement);

    for (Exit exit : exits) {
      Element exitElement = document.createElement("exit");
      exitElement.setAttribute("row", String.valueOf(exit.getRow()));
      exitElement.setAttribute("side", exit.getSide().name());
      exitsElement.appendChild(exitElement);
    }
  }

  /**
   * Hozzáadja a járműveket az XML dokumentumhoz.
   */
  private void appendVehicles(
          Document document,
          Element root,
          List<Vehicle> vehicles
  ) {
    Element vehiclesElement = document.createElement("vehicles");
    root.appendChild(vehiclesElement);

    for (Vehicle vehicle : vehicles) {
      Element vehicleElement = document.createElement("vehicle");
      vehicleElement.setAttribute(
              "id",
              String.valueOf(vehicle.getId())
      );
      vehicleElement.setAttribute(
              "row",
              String.valueOf(vehicle.getPosition().getRow())
      );
      vehicleElement.setAttribute(
              "column",
              String.valueOf(vehicle.getPosition().getColumn())
      );
      vehicleElement.setAttribute(
              "length",
              String.valueOf(vehicle.getLength())
      );
      vehicleElement.setAttribute(
              "orientation",
              vehicle.getOrientation().name()
      );
      vehiclesElement.appendChild(vehicleElement);
    }
  }

  /**
   * Az XML kijárat-elemeiből létrehozza a kijáratlistát.
   */
  private List<Exit> readExits(Element parent) {
    List<Exit> exits = new ArrayList<>();
    NodeList children = parent.getChildNodes();

    for (int i = 0; i < children.getLength(); i++) {
      Node node = children.item(i);

      if (!(node instanceof Element element)) {
        continue;
      }

      if (!"exit".equals(element.getTagName())) {
        throw new XmlGameStateStoreException(
                "Ismeretlen elem található a exits részben."
        );
      }

      int row = parseIntegerAttribute(element, "row");
      ExitEnum side = parseExitSide(
              getRequiredAttribute(element, "side")
      );
      exits.add(new Exit(row, side));
    }

    return exits;
  }

  /**
   * Az XML jármű-elemeiből létrehozza a járműlistát.
   */
  private List<Vehicle> readVehicles(Element parent) {
    List<Vehicle> vehicles = new ArrayList<>();
    NodeList children = parent.getChildNodes();

    for (int i = 0; i < children.getLength(); i++) {
      Node node = children.item(i);

      if (!(node instanceof Element element)) {
        continue;
      }

      if (!"vehicle".equals(element.getTagName())) {
        throw new XmlGameStateStoreException(
                "Ismeretlen elem található a vehicles részben."
        );
      }

      String id = getRequiredAttribute(element, "id");

      if (id.length() != 1) {
        throw new XmlGameStateStoreException(
                "A járműazonosítónak egy karakterből kell állnia."
        );
      }

      int row = parseIntegerAttribute(element, "row");
      int column = parseIntegerAttribute(element, "column");
      int length = parseIntegerAttribute(element, "length");
      Orientation orientation = parseOrientation(
              getRequiredAttribute(element, "orientation")
      );

      vehicles.add(new Vehicle(
              id.charAt(0),
              new Position(row, column),
              length,
              orientation
      ));
    }

    return vehicles;
  }

  /**
   * Visszaadja a kötelező XML-attribútum értékét.
   */
  private String getRequiredAttribute(Element element, String name) {
    if (!element.hasAttribute(name)
            || element.getAttribute(name).isBlank()) {
      throw new XmlGameStateStoreException(
              "Hiányzó vagy üres XML-attribútum: " + name
      );
    }

    return element.getAttribute(name);
  }

  /**
   * Egész számmá alakít egy XML-attribútumot.
   */
  private int parseIntegerAttribute(Element element, String name) {
    String value = getRequiredAttribute(element, name);

    try {
      return Integer.parseInt(value);
    } catch (NumberFormatException exception) {
      throw new XmlGameStateStoreException(
              "Az XML-attribútumnak egész számnak kell lennie: " + name,
              exception
      );
    }
  }

  /**
   * Kikeresi az elvárt közvetlen gyermekelemet.
   */
  private Element getRequiredChild(Element parent, String tagName) {
    Element result = null;
    NodeList children = parent.getChildNodes();

    for (int i = 0; i < children.getLength(); i++) {
      Node node = children.item(i);

      if (node instanceof Element element
              && tagName.equals(element.getTagName())) {
        if (result != null) {
          throw new XmlGameStateStoreException(
                  "Többször szerepel az XML-ben: " + tagName
          );
        }
        result = element;
      }
    }

    if (result == null) {
      throw new XmlGameStateStoreException(
              "Hiányzó XML-elem: " + tagName
      );
    }

    return result;
  }

  /**
   * Kiolvassa a mentett kijutási állapotot.
   */
  private Character readExitedVehicleId(Element root) {
    if (!root.hasAttribute("exitedVehicleId")) {
      return null;
    }

    String value = getRequiredAttribute(root, "exitedVehicleId");

    if (value.length() != 1) {
      throw new XmlGameStateStoreException(
              "A kijutott jármű azonosítója hibás."
      );
    }

    return value.charAt(0);
  }

  /**
   * A szöveges értékből kijáratoldalt készít.
   */
  private ExitEnum parseExitSide(String value) {
    try {
      return ExitEnum.valueOf(value);
    } catch (IllegalArgumentException exception) {
      throw new XmlGameStateStoreException(
              "Érvénytelen kijáratoldal: " + value,
              exception
      );
    }
  }

  /**
   * A szöveges értékből járműtájolást készít.
   */
  private Orientation parseOrientation(String value) {
    try {
      return Orientation.valueOf(value);
    } catch (IllegalArgumentException exception) {
      throw new XmlGameStateStoreException(
              "Érvénytelen járműtájolás: " + value,
              exception
      );
    }
  }
}