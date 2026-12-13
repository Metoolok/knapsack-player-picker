package project_2;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;


public class ExcelReader {

    public static ArrayList<Player> read(String fileName) throws Exception {
        ArrayList<Player> players = new ArrayList<>();
        ZipFile zip = new ZipFile(fileName);

        ArrayList<String> sharedStrings = new ArrayList<>();
        ZipEntry stringsEntry = zip.getEntry("xl/sharedStrings.xml");
        if (stringsEntry != null) {
            Document doc = parseXml(zip.getInputStream(stringsEntry));
            NodeList siList = doc.getElementsByTagNameNS("*", "si");
            for (int i = 0; i < siList.getLength(); i++) {
                Element si = (Element) siList.item(i);
                // a text can be split into parts (<t> tags), so join them
                NodeList tList = si.getElementsByTagNameNS("*", "t");
                String text = "";
                for (int j = 0; j < tList.getLength(); j++) {
                    text += tList.item(j).getTextContent();
                }
                sharedStrings.add(text);
            }
        }

        ZipEntry sheetEntry = zip.getEntry("xl/worksheets/sheet1.xml");
        if (sheetEntry == null) {
            Enumeration<? extends ZipEntry> entries = zip.entries();
            while (entries.hasMoreElements()) {
                ZipEntry e = entries.nextElement();
                if (e.getName().startsWith("xl/worksheets/sheet") && e.getName().endsWith(".xml")) {
                    sheetEntry = e;
                    break;
                }
            }
        }
        if (sheetEntry == null) {
            zip.close();
            throw new Exception("No sheet found in the excel file");
        }


        Document sheet = parseXml(zip.getInputStream(sheetEntry));
        NodeList rows = sheet.getElementsByTagNameNS("*", "row");
        for (int i = 0; i < rows.getLength(); i++) {
            Element row = (Element) rows.item(i);
            NodeList cells = row.getElementsByTagNameNS("*", "c");

            ArrayList<String> values = new ArrayList<>();
            for (int j = 0; j < cells.getLength() && values.size() < 4; j++) {
                String value = getCellValue((Element) cells.item(j), sharedStrings);
                if (value != null && !value.trim().isEmpty()) {
                    values.add(value.trim());
                }
            }
            if (values.size() < 4) {
                continue;
            }

            try {
                String name = values.get(0);
                int position = toInt(values.get(1));
                int rating = toInt(values.get(2));
                int price = toInt(values.get(3));
                players.add(new Player(name, position, rating, price));
            } catch (NumberFormatException e) {

            }
        }

        zip.close();
        return players;
    }

    private static String getCellValue(Element cell, ArrayList<String> sharedStrings) {
        String type = cell.getAttribute("t");


        if (type.equals("inlineStr")) {
            NodeList tList = cell.getElementsByTagNameNS("*", "t");
            String text = "";
            for (int i = 0; i < tList.getLength(); i++) {
                text += tList.item(i).getTextContent();
            }
            return text;
        }

        NodeList vList = cell.getElementsByTagNameNS("*", "v");
        if (vList.getLength() == 0) {
            return null; // empty cell
        }
        String value = vList.item(0).getTextContent();


        if (type.equals("s")) {
            return sharedStrings.get(Integer.parseInt(value.trim()));
        }
        return value; // number
    }

    private static int toInt(String s) {
        return (int) Math.round(Double.parseDouble(s.trim()));
    }

    private static Document parseXml(InputStream in) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document doc = builder.parse(in);
        in.close();
        return doc;
    }
}
