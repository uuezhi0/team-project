package app;

import entity.Book;
import okhttp3.Response;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import use_case.APIInterface;

import javax.xml.parsers.DocumentBuilderFactory;
import java.util.ArrayList;
import java.util.List;

public abstract class APIState implements APIInterface {
    private final String MARC_NS = "http://www.loc.gov/MARC21/slim";
    protected final String BASE_LINK =
            "https://ca01.alma.exlibrisgroup.com/view/sru/01UTORONTO_INST?version=1.2&operation=searchRetrieve&recordSchema=marcxml&maximumRecords=50&query=";


    // --------------------------------------- HELPERS ---------------------------------------
    /**
     * Return the list of books from an API response of length at most numRecords
     *
     * @param response the response from the API call
     * @param numRecords the maximum number of records to return
     * @return the List of Books from the response
     * @throws Exception If something went wrong
     */
    protected List<Book> parse(Response response, int numRecords) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true); // required!
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        factory.setXIncludeAware(false);
        factory.setExpandEntityReferences(false);

        Document doc = factory.newDocumentBuilder().parse(response.body().byteStream());

        // Only matches the inner MARC records, not the outer SRW <record> wrappers
        NodeList records = doc.getElementsByTagNameNS(MARC_NS, "record");

        List<Book> result = new ArrayList<>();

        for (int i = 0; i < records.getLength(); i++) {
            Element record = (Element) records.item(i);

            String mmsId = getControlField(record, "001");
            String author = clean(getFirst(record, "100", "a"));
            String title = clean(getFirst(record, "245", "a"));
            // A record has one AVA field per holding (library + location)
            // check every one, and take the call number from the Robarts holding itself
            for (Element ava : getDataFields(record, "AVA")) {
                String library = firstOrNull(getSubfields(ava, "b"));
                String location = firstOrNull(getSubfields(ava, "j"));

                if ("ROBARTS".equals(library) && "STACKS".equals(location)) {
                    String callNumber = clean(firstOrNull(getSubfields(ava, "d")));
                    result.add(new Book(mmsId, title, author, callNumber));
                    break; // one entry per book, even if Robarts has several holdings
                }
            }
        }
        return result.size() > numRecords ? result.subList(0, numRecords) : result;
    }

    // All <datafield> elements in a record with the given tag
    private List<Element> getDataFields(Element record, String tag) {
        List<Element> result = new ArrayList<>();
        NodeList fields = record.getElementsByTagNameNS(MARC_NS, "datafield");
        for (int i = 0; i < fields.getLength(); i++) {
            Element field = (Element) fields.item(i);
            if (tag.equals(field.getAttribute("tag"))) {
                result.add(field);
            }
        }
        return result;
    }

    // All subfield values with the given code inside one datafield
    private List<String> getSubfields(Element dataField, String code) {
        List<String> result = new ArrayList<>();
        NodeList subs = dataField.getElementsByTagNameNS(MARC_NS, "subfield");
        for (int i = 0; i < subs.getLength(); i++) {
            Element sub = (Element) subs.item(i);
            if (code.equals(sub.getAttribute("code"))) {
                result.add(sub.getTextContent().trim());
            }
        }
        return result;
    }

    // First element of a list, or null if it's empty
    private String firstOrNull(List<String> values) {
        return values.isEmpty() ? null : values.get(0);
    }

    // Convenience: first subfield value for tag + code, or null
    private String getFirst(Element record, String tag, String code) {
        for (Element field : getDataFields(record, tag)) {
            List<String> values = getSubfields(field, code);
            if (!values.isEmpty()) return values.get(0);
        }
        return null;
    }

    // controlfields (001, 005, 008) are a different element with no subfields
    private String getControlField(Element record, String tag) {
        NodeList fields = record.getElementsByTagNameNS(MARC_NS, "controlfield");
        for (int i = 0; i < fields.getLength(); i++) {
            Element f = (Element) fields.item(i);
            if (tag.equals(f.getAttribute("tag"))) return f.getTextContent().trim();
        }
        return null;
    }

    // Strip trailing MARC punctuation like " /", " :", ","
    private String clean(String s) {

        return s == null ? null : s.replaceAll("[\\s/:;,.]+$", "");
    }



}
