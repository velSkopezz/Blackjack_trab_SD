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
    private static final String DTD_PATH = "client/files/historial.dtd";
    private static final String XML_PATH = "client/files/historial.xml";

    private final File xmlFile;

    public HistoryXml() {
        this.xmlFile = new File(XML_PATH);
    }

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
            if (xmlFile.isFile()) {
                doc = builder.parse(xmlFile);
                root = doc.getDocumentElement();
            } else {
                doc = builder.newDocument();
                root = doc.createElement("historial");
                doc.appendChild(root);
            }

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

//    // método completamente hecho por IA
//    /**
//     * Restaura el DTD en la ubicación adecuada desde el XML si ha sido movido.
//     * 
//     * @throws IOException
//     */
//    private void copyDtd() throws IOException {
//        File dtd = new File(DTD_PATH);
//        if (dtd.exists()) {
//            return;
//        }
//        try (InputStream is = HistoryXml.class.getResourceAsStream(DTD_PATH);
//                OutputStream os = new FileOutputStream(dtd)) {
//            byte[] buffer = new byte[1024];
//            int read;
//            while ((read = is.read(buffer)) != -1) {
//                os.write(buffer, 0, read);
//            }
//        }
//    }
}
