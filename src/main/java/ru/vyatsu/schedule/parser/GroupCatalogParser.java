package ru.vyatsu.schedule.parser;

import org.jsoup.Jsoup;
import org.jsoup.nodes.*;
import org.jsoup.select.NodeTraversor;
import org.jsoup.select.NodeVisitor;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.URI;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.*;
import java.util.regex.Pattern;

public class GroupCatalogParser {

    public static final String CATALOG_URL =
        "https://old.vyatsu.ru/studentu-1/spravochnaya-informatsiya/" +
        "raspisanie-zanyatiy-dlya-studentov.html";

    private static final Pattern PDF_PATH = Pattern.compile(
        "/reports/schedule/Group/(\\d{1,20})_([12])_(\\d{8})_(\\d{8})\\.pdf",
        Pattern.CASE_INSENSITIVE
    );

    private static final DateTimeFormatter FILE_DATE = DateTimeFormatter
        .ofPattern("ddMMuuuu").withResolverStyle(ResolverStyle.STRICT);

    private static final Set<String> HOSTS = Set.of(
        "old.vyatsu.ru", "www.vyatsu.ru", "vyatsu.ru"
    );

    private record Link(String externalId, PublishedPeriod period) {}
    private record PeriodKey(int semester, LocalDate start, LocalDate end) {}

    public GroupCatalog parse(byte[] html) throws IOException {
        Document document = Jsoup.parse(
            new ByteArrayInputStream(html), null, CATALOG_URL
        );

        Map<String, Map<PeriodKey, PublishedPeriod>> periods = new LinkedHashMap<>();
        Map<String, Set<String>> names = new LinkedHashMap<>();
        List<String> issues = new ArrayList<>();

        for (Element anchor : document.select("a[href]")) {
            try {
                Link link = parseLink(anchor.absUrl("href"));

                if (link != null) {
                    String id = link.externalId();
                    PublishedPeriod period = link.period();
                    PeriodKey key = new PeriodKey(period.semester(), period.start(), period.end());

                    periods
                        .computeIfAbsent(id, k -> new LinkedHashMap<>())
                        .put(key, period);

                    String label = nameNear(anchor, id);
                    if (label != null) {
                        names.computeIfAbsent(id, k -> new LinkedHashSet<>()).add(label);
                    }
                }
            } catch (IllegalArgumentException ex) {
                issues.add("Некорректная ссылка: " + anchor.attr("href"));
            }
        }

        // Запасной способ: если название вынесено в предыдущий элемент HTML.
        Map<String, Set<String>> orderedNames = namesInDocumentOrder(document);
        for (var entry : orderedNames.entrySet()) {
            Set<String> actual = names.computeIfAbsent(
                entry.getKey(), k -> new LinkedHashSet<>()
            );
            if (actual.isEmpty()) {
                actual.addAll(entry.getValue());
            }
        }

        List<CatalogGroup> groups = new ArrayList<>();
        for (var entry : periods.entrySet()) {
            String id = entry.getKey();
            Set<String> labels = names.getOrDefault(id, Set.of());

            if (labels.size() == 1) {
                List<PublishedPeriod> published = entry.getValue().values().stream()
                    .sorted(Comparator.comparing(PublishedPeriod::start)
                        .thenComparing(PublishedPeriod::end)
                        .thenComparingInt(PublishedPeriod::semester))
                    .toList();

                groups.add(new CatalogGroup(id, labels.iterator().next(), published));
            } else {
                issues.add("ID " + id + ": отсутствует или неоднозначно название " + labels);
            }
        }

        groups.sort(Comparator.comparing(CatalogGroup::name, String.CASE_INSENSITIVE_ORDER)
            .thenComparing(CatalogGroup::externalId));

        if (groups.isEmpty()) {
            throw new IOException("В каталоге не найдено ни одной группы с PDF");
        }

        return new GroupCatalog(List.copyOf(groups), List.copyOf(issues));
    }

    private Link parseLink(String href) {
        if (href == null || href.isBlank()) {
            return null;
        }

        URI uri;
        try {
            uri = URI.create(href);
        } catch (IllegalArgumentException ex) {
            return null;
        }

        String scheme = uri.getScheme();
        String host = uri.getHost();
        if (scheme == null || host == null || uri.getUserInfo() != null
            || !HOSTS.contains(host.toLowerCase(Locale.ROOT))
            || !(scheme.equalsIgnoreCase("https") || scheme.equalsIgnoreCase("http"))
            || (uri.getPort() != -1 && uri.getPort() != 443 && uri.getPort() != 80)) {
            return null;
        }

        var matcher = PDF_PATH.matcher(uri.getPath());
        if (!matcher.matches()) {
            return null;
        }

        try {
            LocalDate start = LocalDate.parse(matcher.group(3), FILE_DATE);
            LocalDate end = LocalDate.parse(matcher.group(4), FILE_DATE);
            if (start.isAfter(end)) {
                throw new IllegalArgumentException("Начало периода позже окончания");
            }

            PublishedPeriod period = new PublishedPeriod(
                Integer.parseInt(matcher.group(2)), start, end,
                "https://" + host.toLowerCase(Locale.ROOT) + uri.getPath()
            );
            return new Link(matcher.group(1), period);
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Некорректная дата периода", ex);
        }
    }

    private Link safeLink(Element anchor) {
        try {
            return parseLink(anchor.absUrl("href"));
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    private String nameNear(Element anchor, String externalId) {
        Element node = anchor;

        while (node != null) {
            Set<String> labels = GroupNames.findAll(node.text());

            if (labels.size() > 1) {
                return null;
            }

            if (labels.size() == 1) {
                Set<String> ids = new HashSet<>();
                for (Element a : node.select("a[href]")) {
                    Link link = safeLink(a);
                    if (link != null) {
                        ids.add(link.externalId());
                    }
                }

                if (ids.isEmpty() || ids.equals(Set.of(externalId))) {
                    return labels.iterator().next();
                }
                return null;
            }

            if (Set.of("table", "body", "html", "#root").contains(node.tagName())) {
                return null;
            }
            node = node.parent();
        }

        return null;
    }

    private Map<String, Set<String>> namesInDocumentOrder(Document document) {
        Map<String, Set<String>> labels = new LinkedHashMap<>();

        NodeTraversor.traverse(new NodeVisitor() {
            private String currentName;
            private final Set<String> ids = new HashSet<>();

            private void finish() {
                if (currentName != null && ids.size() == 1) {
                    labels.computeIfAbsent(ids.iterator().next(), k -> new LinkedHashSet<>())
                        .add(currentName);
                }
            }

            @Override
            public void head(Node node, int depth) {
                if (node instanceof TextNode text && !insideLinkOrScript(node)) {
                    for (String name : GroupNames.findAll(text.getWholeText())) {
                        finish();
                        currentName = name;
                        ids.clear();
                    }
                } else if (node instanceof Element element && element.tagName().equals("a")
                    && element.hasAttr("href") && currentName != null) {
                    Link link = safeLink(element);
                    if (link != null) {
                        ids.add(link.externalId());
                    }
                }
            }

            @Override
            public void tail(Node node, int depth) {
                if (depth == 0) {
                    finish();
                }
            }
        }, document);

        return labels;
    }

    private boolean insideLinkOrScript(Node node) {
        for (Node parent = node.parent(); parent != null; parent = parent.parent()) {
            if (parent instanceof Element element
                && Set.of("a", "script", "style").contains(element.tagName())) {
                return true;
            }
        }
        return false;
    }
}
