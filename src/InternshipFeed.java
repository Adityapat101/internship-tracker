import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URLConnection;
import java.util.ArrayList;
import java.util.List;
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
            // The feed comes from the internet and only needs ordinary XML tags.
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            var parser = factory.newDocumentBuilder();
            parser.setErrorHandler(new DefaultHandler());
            Element feed = parser.parse(response).getDocumentElement();
            if (!feed.getTagName().equals("rss")) {
                throw new IOException("Expected an RSS feed.");
            }

            List<Posting> postings = new ArrayList<>();
            NodeList items = feed.getElementsByTagName("item");
            for (int i = 0; i < items.getLength(); i++) {
                Element item = (Element) items.item(i);
                String title = text(item, null, "title");
                String link = text(item, null, "link");
                String type = text(item, JOBICY_NAMESPACE, "job_type");
                if (type.equalsIgnoreCase("Internship") && !title.isEmpty() && !link.isEmpty()) {
                    String company = text(item, JOBICY_NAMESPACE, "company");
                    String location = text(item, JOBICY_NAMESPACE, "location");
                    postings.add(new Posting(title, company, location, link));
                }
            }
            return postings;
        } catch (ParserConfigurationException | SAXException e) {
            throw new IOException("The job feed could not be parsed.", e);
        }
    }

    private static String text(Element item, String namespace, String name) {
        Node field = item.getElementsByTagNameNS(namespace, name).item(0);
        return field == null ? "" : field.getTextContent().strip();
    }

    record Posting(String title, String company, String location, String link) {
    }
}
