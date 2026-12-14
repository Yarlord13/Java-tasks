package parser;

import domain.Address;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class XmlAddressParser implements AddressParser {

    private static final String ITEM_TAG = "item";
    private static final String ATTR_CITY = "city";
    private static final String ATTR_STREET = "street";
    private static final String ATTR_HOUSE = "house";
    private static final String ATTR_FLOOR = "floor";

    @Override
    public List<Address> parse(Path filePath) throws IOException {
        try (InputStream in = Files.newInputStream(filePath)) {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();

            factory.setFeature(
                    "http://apache.org/xml/features/disallow-doctype-decl", true);

            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.parse(in);

            NodeList items = document.getElementsByTagName(ITEM_TAG);
            List<Address> records = new ArrayList<>(items.getLength());
            for (int i = 0; i < items.getLength(); i++) {
                Element item = (Element) items.item(i);
                Address record = toRecord(item);
                if (record != null) {
                    records.add(record);
                }
            }
            return records;
        } catch (ParserConfigurationException | SAXException e) {
            throw new IOException("Не удалось разобрать XML-файл: " + filePath, e);
        }
    }

    private Address toRecord(Element item) {
        try {
            String city = item.getAttribute(ATTR_CITY).trim();
            String street = item.getAttribute(ATTR_STREET).trim();
            int house = Integer.parseInt(item.getAttribute(ATTR_HOUSE).trim());
            int floor = Integer.parseInt(item.getAttribute(ATTR_FLOOR).trim());
            if (city.isEmpty() || street.isEmpty()) {
                return null;
            }
            return new Address(city, street, house, floor);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
