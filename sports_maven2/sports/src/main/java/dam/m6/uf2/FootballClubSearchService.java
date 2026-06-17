package dam.m6.uf2;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class FootballClubSearchService {
    private static final Pattern GROUP_PATTERN = Pattern.compile("grup-(\\d+)");
    private static final Pattern INTEGER_PATTERN = Pattern.compile("-?\\d+");
    private static final String DETAILS_SECTION_MATCH = "horari i lloc de partits";
    private static final String DETAILS_SECTION_TRAINING = "horari i lloc d'entrenament";

    private final HtmlFetcher htmlFetcher;

    public FootballClubSearchService(HtmlFetcher htmlFetcher) {
        this.htmlFetcher = htmlFetcher;
    }

    public List<FootballClubInfo> search(FootballClubSearchRequest request) throws IOException {
        List<FootballClubInfo> clubs = new ArrayList<>();
        for (FootballCompetition competition : request.getCompetitions()) {
            clubs.addAll(loadCompetition(request, competition));
        }
        clubs.sort(Comparator
            .comparing(FootballClubInfo::getCompetition)
            .thenComparingInt(FootballClubInfo::getGroup)
            .thenComparingInt(FootballClubInfo::getPosition));

        if (request.isIncludeDetails()) {
            enrichWithDetails(clubs);
        }
        return clubs;
    }

    private List<FootballClubInfo> loadCompetition(
        FootballClubSearchRequest request,
        FootballCompetition competition
    ) throws IOException {
        List<FootballClubInfo> matches = new ArrayList<>();
        List<String> urls = competition.buildClassificationUrls(request.getSeason(), request.getGroups());
        for (String url : urls) {
            matches.addAll(loadPage(request, competition, url));
            if (reachedLimit(request, matches.size())) {
                break;
            }
        }
        return trimToLimit(request, matches);
    }

    private List<FootballClubInfo> loadPage(
        FootballClubSearchRequest request,
        FootballCompetition competition,
        String url
    ) throws IOException {
        String html = htmlFetcher.fetch(url);
        List<FootballClubInfo> clubs = parseCompetitionPage(html, url, competition);
        return filterMatches(clubs, request);
    }

    private List<FootballClubInfo> filterMatches(
        List<FootballClubInfo> clubs,
        FootballClubSearchRequest request
    ) {
        List<FootballClubInfo> matches = new ArrayList<>();
        for (FootballClubInfo club : clubs) {
            if (matchesQuery(club, request.getQuery())) {
                matches.add(club);
            }
        }
        return trimToLimit(request, matches);
    }

    private boolean matchesQuery(FootballClubInfo club, String query) {
        if (query.isEmpty()) {
            return true;
        }
        String normalizedQuery = query.toLowerCase(Locale.ROOT);
        return club.getName().toLowerCase(Locale.ROOT).contains(normalizedQuery);
    }

    private boolean reachedLimit(FootballClubSearchRequest request, int currentSize) {
        return request.getLimit() > 0 && currentSize >= request.getLimit();
    }

    private List<FootballClubInfo> trimToLimit(
        FootballClubSearchRequest request,
        List<FootballClubInfo> clubs
    ) {
        if (!reachedLimit(request, clubs.size())) {
            return clubs;
        }
        return new ArrayList<>(clubs.subList(0, request.getLimit()));
    }

    List<FootballClubInfo> parseCompetitionPage(
        String html,
        String pageUrl,
        FootballCompetition competition
    ) {
        Document document = Jsoup.parse(html, pageUrl);
        Element table = document.selectFirst("table.fcftable-e");
        if (table == null) {
            throw new IllegalStateException("No s'ha trobat la taula de classificació a " + pageUrl);
        }

        int group = extractGroup(pageUrl);
        List<FootballClubInfo> clubs = new ArrayList<>();
        for (Element row : table.select("tbody tr")) {
            FootballClubInfo club = parseClubRow(row, competition, group, pageUrl);
            if (club != null) {
                clubs.add(club);
            }
        }
        return clubs;
    }

    private FootballClubInfo parseClubRow(
        Element row,
        FootballCompetition competition,
        int group,
        String pageUrl
    ) {
        Elements cells = row.select("> td");
        if (cells.size() < 8) {
            return null;
        }

        Integer position = parseLeadingInteger(cells.get(0).text());
        Element nameLink = row.selectFirst("td.tl.resumida a");
        if (position == null || nameLink == null) {
            return null;
        }

        FootballClubInfo club = new FootballClubInfo();
        club.setCompetition(competition);
        club.setGroup(group);
        club.setPosition(position);
        club.setName(cleanText(nameLink.text()));
        club.setClassificationUrl(pageUrl);
        club.setTeamCalendarUrl(nameLink.absUrl("href"));
        club.setTeamProfileUrl(extractTeamProfileUrl(row));
        fillStats(club, extractStats(cells));
        return club;
    }

    private List<Integer> extractStats(Elements cells) {
        List<Integer> stats = new ArrayList<>();
        for (Element cell : cells) {
            Integer value = parseStrictInteger(cell.text());
            if (value != null) {
                stats.add(value);
            }
        }
        if (!stats.isEmpty()) {
            stats.remove(0);
        }
        return stats;
    }

    private void fillStats(FootballClubInfo club, List<Integer> stats) {
        if (stats.size() < 16) {
            throw new IllegalStateException("Fila de classificació incompleta per a " + club.getName());
        }

        int offset = hasCoefficient(stats) ? 1 : 0;
        club.setPoints(stats.get(0));
        if (offset == 1) {
            club.setCoefficient(stats.get(1));
        }
        club.setMatchesPlayed(stats.get(1 + offset));
        club.setWins(stats.get(2 + offset));
        club.setDraws(stats.get(3 + offset));
        club.setLosses(stats.get(4 + offset));
        club.setGoalsFor(stats.get(stats.size() - 3));
        club.setGoalsAgainst(stats.get(stats.size() - 2));
        club.setSanctionPoints(stats.get(stats.size() - 1));
    }

    private boolean hasCoefficient(List<Integer> stats) {
        return stats.size() == 17;
    }

    private String extractTeamProfileUrl(Element row) {
        Element link = row.selectFirst("a[href*=/equip/]");
        return link == null ? null : link.absUrl("href");
    }

    private int extractGroup(String pageUrl) {
        Matcher matcher = GROUP_PATTERN.matcher(pageUrl);
        if (!matcher.find()) {
            throw new IllegalStateException("No s'ha pogut extreure el grup de " + pageUrl);
        }
        return Integer.parseInt(matcher.group(1));
    }

    private Integer parseLeadingInteger(String text) {
        Matcher matcher = INTEGER_PATTERN.matcher(text);
        if (!matcher.find()) {
            return null;
        }
        return Integer.parseInt(matcher.group());
    }

    private Integer parseStrictInteger(String text) {
        String cleaned = text.trim();
        if (cleaned.isEmpty() || !INTEGER_PATTERN.matcher(cleaned).matches()) {
            return null;
        }
        return Integer.parseInt(cleaned);
    }

    private String cleanText(String value) {
        return value.replace('\u00a0', ' ').trim();
    }

    private void enrichWithDetails(List<FootballClubInfo> clubs) throws IOException {
        for (FootballClubInfo club : clubs) {
            if (club.getTeamProfileUrl() != null) {
                enrichClub(club);
            }
        }
    }

    private void enrichClub(FootballClubInfo club) throws IOException {
        String html = htmlFetcher.fetch(club.getTeamProfileUrl());
        Document document = Jsoup.parse(html, club.getTeamProfileUrl());
        Element detailsTable = findDetailsTable(document);
        if (detailsTable == null) {
            return;
        }

        String section = "";
        for (Element row : detailsTable.select("tbody tr")) {
            section = updateSection(section, row);
            if (!row.hasClass("subth")) {
                applyDetailRow(club, section, row.text());
            }
        }
    }

    private Element findDetailsTable(Document document) {
        for (Element table : document.select("table.fcftable")) {
            Element header = table.selectFirst("th");
            if (header != null && "Altres Dades".equalsIgnoreCase(header.text().trim())) {
                return table;
            }
        }
        return null;
    }

    private String updateSection(String currentSection, Element row) {
        if (!row.hasClass("subth")) {
            return currentSection;
        }
        String text = row.text().trim().toLowerCase(Locale.ROOT);
        if (text.contains(DETAILS_SECTION_MATCH)) {
            return DETAILS_SECTION_MATCH;
        }
        if (text.contains(DETAILS_SECTION_TRAINING)) {
            return DETAILS_SECTION_TRAINING;
        }
        return currentSection;
    }

    private void applyDetailRow(FootballClubInfo club, String section, String rowText) {
        if (DETAILS_SECTION_MATCH.equals(section)) {
            applyMatchDetail(club, rowText);
            return;
        }
        if (DETAILS_SECTION_TRAINING.equals(section)) {
            applyTrainingDetail(club, rowText);
        }
    }

    private void applyMatchDetail(FootballClubInfo club, String rowText) {
        if (rowText.startsWith("Horari:")) {
            club.setMatchTime(extractValue(rowText));
        }
        if (rowText.startsWith("Terreny de Joc:")) {
            club.setMatchVenue(extractValue(rowText));
        }
    }

    private void applyTrainingDetail(FootballClubInfo club, String rowText) {
        if (rowText.startsWith("Dia:")) {
            club.setTrainingDays(extractValue(rowText));
        }
        if (rowText.startsWith("Horari:")) {
            club.setTrainingTime(extractValue(rowText));
        }
        if (rowText.startsWith("Terreny d'Entrenament:")) {
            club.setTrainingVenue(extractValue(rowText));
        }
    }

    private String extractValue(String rowText) {
        int separator = rowText.indexOf(':');
        return separator < 0 ? rowText.trim() : rowText.substring(separator + 1).trim();
    }
}
