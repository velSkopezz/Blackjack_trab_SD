package client.files;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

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
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import common.RoundResult.Outcome;

/**
 * Clase de dominio que se comunica con el XML de los registros del jugador.
 */
public class HistoryXml {
    private static final String XML_PATH = "data/playerdata/historial.xml";

    public HistoryXml() { }

    /**
     * Añade una ronda al historial.
     *
     * @param tableId
     * @param time    momento en que el jugador se une a la mesa
     * @param outcome resultado de la ronda
     * @param amount  dinero ganado o perdido
     */
    public synchronized void addRound(String tableId, String time, Outcome outcome, int amount) {
        try {
            DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = dbf.newDocumentBuilder();

            Document doc;
            Element root;
            
            doc = builder.parse(new File(XML_PATH));
            root = doc.getDocumentElement();

            Element table = findTable(root, tableId, time);
            if (table == null) {
                table = doc.createElement("mesa");
                table.setAttribute("id", tableId);
                table.setAttribute("tiempo", time);
                root.appendChild(table);
            }

            Element round = doc.createElement("ronda");
            Element move = doc.createElement("movimiento");
            move.setAttribute("relacion", outcome.getRatio());
            move.setTextContent(String.valueOf(amount));
            round.appendChild(move);
            table.appendChild(round);

            TransformerFactory transformerFactory = TransformerFactory.newInstance();
    		Transformer transformer = transformerFactory.newTransformer();
    		DOMSource source = new DOMSource(doc);
			StreamResult result = new StreamResult(new File(XML_PATH));
			transformer.transform(source, result);
        } catch (IOException | TransformerException | SAXException | ParserConfigurationException e) {
            e.printStackTrace();
        }
    }

    /**
     * Proporciona el Element de la mesa con el ID y la hora proporcionadas.
     * 
     * El ID de la mesa y la hora conforman el identificador en el documento XML.
     * 
     * Si no existiera, devuelve null.
     * 
     * @param root
     * @param tableId
     * @param time
     * @return Element de la mesa o {@code null} si no existiese en el documento
     */
    private Element findTable(Element root, String tableId, String time) {
        NodeList tables = root.getElementsByTagName("mesa");
        for (int i = 0; i < tables.getLength(); i++) {
            Element table = (Element) tables.item(i);
            if (table.getAttribute("id").equals(tableId) && table.getAttribute("tiempo").equals(time)) {
                return table;
            }
        }
        return null;
    }
}
