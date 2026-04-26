package pokedexapp.service;

import pokedexapp.dao.RssDAO;
import pokedexapp.model.RssFeed;
import javax.xml.stream.XMLEventReader;
import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.events.Attribute;
import javax.xml.stream.events.XMLEvent;
import java.io.InputStream;
import java.io.StringReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;

public class RssService {

    public static final String DEFAULT_FEED_URL = "https://pokejungle.net/feed/";

    private final RssDAO rssDAO = new RssDAO();

    public int fetchAndStore() throws Exception {
        return fetchAndStore(DEFAULT_FEED_URL);
    }

    public int fetchAndStore(String rssUrl) throws Exception {
        List<RssFeed> items = fetch(rssUrl);
        Path assets = ensureAssetsDir();

        int count = 0;
        for (RssFeed f : items) {
            String localPath = null;
            if (f.getImageUrl() != null && !f.getImageUrl().isBlank()) {
                try {
                    localPath = downloadImage(f.getImageUrl(), assets);
                } catch (Exception ignored) {
                }
            }
            f.setLocalImagePath(localPath);

            rssDAO.insertRssFeed(f);
            count++;
        }
        return count;
    }

    public List<RssFeed> fetch() throws Exception {
        return fetch(DEFAULT_FEED_URL);
    }

    public List<RssFeed> fetch(String rssUrl) throws Exception {
        return parseRss(rssUrl);
    }

    private List<RssFeed> parseRss(String rssUrl) throws Exception {
        List<RssFeed> list = new ArrayList<>();

        HttpURLConnection conn = (HttpURLConnection) new URL(rssUrl).openConnection();
        conn.setConnectTimeout(10_000);
        conn.setReadTimeout(15_000);
        conn.setRequestProperty("User-Agent", "PokedexApp/1.0");

        try (InputStream in = conn.getInputStream()) {
            String xml = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            xml = sanitizeXml(xml);

            XMLInputFactory f = XMLInputFactory.newInstance();
            XMLEventReader r = f.createXMLEventReader(new StringReader(xml));

            RssFeed current = null;
            String currentElement = null;

            while (r.hasNext()) {
                XMLEvent e = r.nextEvent();

                if (e.isStartElement()) {
                    String name = e.asStartElement().getName().getLocalPart();
                    currentElement = name;

                    if ("item".equalsIgnoreCase(name) || "entry".equalsIgnoreCase(name)) {
                        current = new RssFeed();
                    }

                    if ("enclosure".equalsIgnoreCase(name) && current != null) {
                        Iterator<?> it = e.asStartElement().getAttributes();
                        String url = null, type = null;
                        while (it.hasNext()) {
                            Attribute a = (Attribute) it.next();
                            String an = a.getName().getLocalPart();
                            if ("url".equalsIgnoreCase(an)) {
                                url = a.getValue();
                            }
                            if ("type".equalsIgnoreCase(an)) {
                                type = a.getValue();
                            }
                        }
                        if (url != null && type != null && type.toLowerCase().startsWith("image")) {
                            current.setImageUrl(url);
                        }
                    }

                    if (("content".equalsIgnoreCase(name) || "thumbnail".equalsIgnoreCase(name)) && current != null) {
                        Iterator<?> it = e.asStartElement().getAttributes();
                        while (it.hasNext()) {
                            Attribute a = (Attribute) it.next();
                            if ("url".equalsIgnoreCase(a.getName().getLocalPart())) {
                                String url = a.getValue();
                                if (url != null && !url.isBlank()) {
                                    current.setImageUrl(url);
                                }
                            }
                        }
                    }
                } else if (e.isCharacters() && current != null && currentElement != null) {
                    String txt = e.asCharacters().getData().trim();
                    if (txt.isEmpty()) {
                        continue;
                    }

                    switch (currentElement.toLowerCase()) {
                        case "title":
                            if (current.getTitle() == null) {
                                current.setTitle(txt);
                            }
                            break;
                        case "link":
                            if (current.getLink() == null) {
                                current.setLink(txt);
                            }
                            break;
                        case "pubdate":
                        case "updated":
                            if (current.getPubDate() == null) {
                                current.setPubDate(parseDate(txt));
                            }
                            break;
                    }
                } else if (e.isEndElement()) {
                    String name = e.asEndElement().getName().getLocalPart();
                    if (("item".equalsIgnoreCase(name) || "entry".equalsIgnoreCase(name)) && current != null) {
                        if (current.getPubDate() == null) {
                            current.setPubDate(LocalDateTime.now());
                        }
                        if (current.getTitle() == null) {
                            current.setTitle("(no title)");
                        }
                        if (current.getLink() == null) {
                            current.setLink("");
                        }
                        list.add(current);
                        current = null;
                    }
                    currentElement = null;
                }
            }
        }
        return list;
    }

    private String sanitizeXml(String xml) {
        xml = xml.replaceAll("(?is)<script\\b[^>]*>.*?</script>", "");
        xml = xml.replaceAll("(?i)(<\\w+[^>]*?)\\sasync(\\s|>)", "$1 async=\"async\"$2");
        xml = xml.replaceAll("(?i)(<\\w+[^>]*?)\\sdefer(\\s|>)", "$1 defer=\"defer\"$2");
        return xml;
    }

    private LocalDateTime parseDate(String s) {
        List<DateTimeFormatter> fmts = List.of(
                DateTimeFormatter.RFC_1123_DATE_TIME,
                DateTimeFormatter.ISO_DATE_TIME
        );
        for (DateTimeFormatter f : fmts) {
            try {
                return ZonedDateTime.parse(s, f).toLocalDateTime();
            } catch (DateTimeParseException ignored) {
            }
            try {
                return LocalDateTime.parse(s, f);
            } catch (DateTimeParseException ignored2) {
            }
        }
        return LocalDateTime.now();
    }

    private Path ensureAssetsDir() throws java.io.IOException {
        Path dir = Paths.get(System.getProperty("user.dir"), "assets", "rss");
        Files.createDirectories(dir);
        return dir;
    }

    private String downloadImage(String imgUrl, Path destDir) throws java.io.IOException {
        URL url = new URL(imgUrl);
        String fileName = sanitizeFileName(Paths.get(url.getPath()).getFileName().toString());
        if (fileName.isBlank()) {
            fileName = "img_" + System.currentTimeMillis() + ".jpg";
        }

        Path out = destDir.resolve(fileName);
        try (InputStream in = url.openStream()) {
            Files.copy(in, out, StandardCopyOption.REPLACE_EXISTING);
        }
        return Paths.get("assets", "rss", fileName).toString().replace('\\', '/');
    }

    private String sanitizeFileName(String name) {
        return name.replaceAll("[^a-zA-Z0-9._-]", "_");
    }
}
