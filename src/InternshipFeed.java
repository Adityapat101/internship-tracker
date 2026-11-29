import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URLConnection;
import java.util.ArrayList;
import java.util.List;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

final class InternshipFeed {
    private static final String FEED_URL = "https://jobicy.com/jobs/feed?type=internship";
    private static final String JOBICY_NAMESPACE = "https://jobicy.com";

    private InternshipFeed() {
    }

    static List<Posting> fetch() throws IOException {
        URLConnection connection = URI.create(FEED_URL).toURL().openConnection();
        connection.setConnectTimeout(10_000);
        connection.setReadTimeout(10_000);
        try (InputStream response = connection.getInputStream()) {
            return read(response);
        } catch (IOException e) {
            throw new IOException("Could not read the Jobicy feed: " + e.getMessage(), e);
        }
    }

    static List<Posting> read(InputStream response) throws IOException {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newDefaultInstance();
            factory.setNamespaceAware(true);
            // Block XML instructions that could try to read other files.
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            DocumentBuilder parser = factory.newDocumentBuilder();
            parser.setErrorHandler(new DefaultHandler());
            Element feed = parser.parse(response).getDocumentElement();
            if (!feed.getTagName().equals("rss")) {
                throw new IOException("Expected an RSS feed.");
            }

            List<Posting> postings = new ArrayList<>();
            NodeList items = feed.getElementsByTagName("item");
            for (int i = 0; i < items.getLength(); i++) {
                Element item = (Element) items.item(i);
                String type = tagText(item, JOBICY_NAMESPACE, "job_type");
                if (!type.equalsIgnoreCase("Internship")) {
                    continue;
                }

                String title = tagText(item, null, "title");
                String link = tagText(item, null, "link");
                if (!title.isEmpty() && !link.isEmpty()) {
                    String company = tagText(item, JOBICY_NAMESPACE, "company");
                    String location = tagText(item, JOBICY_NAMESPACE, "location");
                    postings.add(new Posting(title, company, location, link));
                }
            }
            return postings;
        } catch (ParserConfigurationException | SAXException e) {
            throw new IOException("The job feed could not be parsed.", e);
        }
    }

    private static String tagText(Element item, String namespace, String name) {
        Node field = item.getElementsByTagNameNS(namespace, name).item(0);
        return field == null ? "" : field.getTextContent().strip();
    }

    record Posting(String title, String company, String location, String link) {
    }
}
