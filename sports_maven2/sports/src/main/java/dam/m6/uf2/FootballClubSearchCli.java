package dam.m6.uf2;

import java.io.IOException;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class FootballClubSearchCli {
    private static final String DEFAULT_SEASON = "2526";

    public static void main(String[] args) throws IOException {
        FootballClubSearchCli cli = new FootballClubSearchCli();
        cli.run(args);
    }

    public void run(String[] args) throws IOException {
        CliOptions options = parseArgs(args);
        if (options.help) {
            System.out.println(buildHelp());
            return;
        }

        FootballClubSearchRequest request = new FootballClubSearchRequest(
            options.season,
            options.query,
            options.competitions,
            options.groups,
            options.includeDetails,
            options.limit
        );

        FootballClubSearchService service = new FootballClubSearchService(new HttpUrlHtmlFetcher());
        List<FootballClubInfo> clubs = service.search(request);
        printResults(clubs, options.format);
    }

    private CliOptions parseArgs(String[] args) {
        CliOptions options = new CliOptions();
        for (int index = 0; index < args.length; index++) {
            String arg = args[index];
            if ("--help".equals(arg)) {
                options.help = true;
                continue;
            }
            if ("--include-details".equals(arg)) {
                options.includeDetails = true;
                continue;
            }
            if ("--query".equals(arg)) {
                options.query = readValue(args, ++index, arg);
                continue;
            }
            if ("--season".equals(arg)) {
                options.season = readValue(args, ++index, arg);
                continue;
            }
            if ("--category".equals(arg)) {
                options.competitions.add(FootballCompetition.fromCliValue(readValue(args, ++index, arg)));
                continue;
            }
            if ("--group".equals(arg)) {
                options.groups.add(Integer.parseInt(readValue(args, ++index, arg)));
                continue;
            }
            if ("--limit".equals(arg)) {
                options.limit = Integer.parseInt(readValue(args, ++index, arg));
                continue;
            }
            if ("--format".equals(arg)) {
                options.format = readValue(args, ++index, arg);
                continue;
            }
            throw new IllegalArgumentException("Argument no reconegut: " + arg);
        }

        if (options.competitions.isEmpty()) {
            options.competitions = FootballCompetition.allCompetitions();
        }
        return options;
    }

    private String readValue(String[] args, int index, String optionName) {
        if (index >= args.length) {
            throw new IllegalArgumentException("Falta el valor de " + optionName);
        }
        return args[index];
    }

    private void printResults(List<FootballClubInfo> clubs, String format) {
        if ("json".equalsIgnoreCase(format)) {
            System.out.println(toJson(clubs));
            return;
        }
        printText(clubs);
    }

    private void printText(List<FootballClubInfo> clubs) {
        if (clubs.isEmpty()) {
            System.out.println("No s'han trobat equips amb els filtres indicats.");
            return;
        }
        for (FootballClubInfo club : clubs) {
            System.out.println(buildSummaryLine(club));
            printOptionalDetail("perfil", club.getTeamProfileUrl());
            printOptionalDetail("calendari", club.getTeamCalendarUrl());
            printOptionalDetail("partit", buildMatchDetail(club));
            printOptionalDetail("entrenament", buildTrainingDetail(club));
        }
    }

    private String buildSummaryLine(FootballClubInfo club) {
        List<String> parts = new ArrayList<>();
        parts.add(club.getName());
        parts.add(club.getCompetition().getDisplayName() + " G" + club.getGroup());
        parts.add("pos. " + club.getPosition());
        parts.add(club.getPoints() + " pts");
        parts.add("PJ " + club.getMatchesPlayed());
        parts.add("G " + club.getWins() + " E " + club.getDraws() + " P " + club.getLosses());
        parts.add("GF " + club.getGoalsFor() + " GC " + club.getGoalsAgainst());
        if (club.getCoefficient() != null) {
            parts.add("coef. " + club.getCoefficient());
        }
        if (club.getSanctionPoints() != null && club.getSanctionPoints() > 0) {
            parts.add("sanció " + club.getSanctionPoints());
        }
        return String.join(" | ", parts);
    }

    private String buildMatchDetail(FootballClubInfo club) {
        if (club.getMatchTime() == null && club.getMatchVenue() == null) {
            return null;
        }
        return joinNonEmpty(club.getMatchTime(), club.getMatchVenue());
    }

    private String buildTrainingDetail(FootballClubInfo club) {
        if (club.getTrainingDays() == null && club.getTrainingTime() == null
            && club.getTrainingVenue() == null) {
            return null;
        }
        return joinNonEmpty(club.getTrainingDays(), club.getTrainingTime(), club.getTrainingVenue());
    }

    private String joinNonEmpty(String... values) {
        List<String> parts = new ArrayList<>();
        for (String value : values) {
            if (value != null && !value.trim().isEmpty()) {
                parts.add(value.trim());
            }
        }
        return String.join(" | ", parts);
    }

    private void printOptionalDetail(String label, String value) {
        if (value != null && !value.trim().isEmpty()) {
            System.out.println("  - " + label + ": " + value);
        }
    }

    private String toJson(List<FootballClubInfo> clubs) {
        StringBuilder json = new StringBuilder();
        json.append("[\n");
        for (int index = 0; index < clubs.size(); index++) {
            if (index > 0) {
                json.append(",\n");
            }
            json.append(toJsonObject(clubs.get(index)));
        }
        json.append("\n]");
        return json.toString();
    }

    private String toJsonObject(FootballClubInfo club) {
        StringBuilder json = new StringBuilder();
        json.append("  {");
        appendJsonField(json, "name", club.getName(), true);
        appendJsonField(json, "competition", club.getCompetition().getDisplayName(), false);
        appendJsonField(json, "group", String.valueOf(club.getGroup()), false);
        appendJsonField(json, "position", String.valueOf(club.getPosition()), false);
        appendJsonField(json, "points", String.valueOf(club.getPoints()), false);
        appendJsonField(json, "matchesPlayed", String.valueOf(club.getMatchesPlayed()), false);
        appendJsonField(json, "wins", String.valueOf(club.getWins()), false);
        appendJsonField(json, "draws", String.valueOf(club.getDraws()), false);
        appendJsonField(json, "losses", String.valueOf(club.getLosses()), false);
        appendJsonField(json, "goalsFor", String.valueOf(club.getGoalsFor()), false);
        appendJsonField(json, "goalsAgainst", String.valueOf(club.getGoalsAgainst()), false);
        appendJsonField(json, "coefficient", nullableNumber(club.getCoefficient()), false);
        appendJsonField(json, "sanctionPoints", nullableNumber(club.getSanctionPoints()), false);
        appendJsonField(json, "classificationUrl", club.getClassificationUrl(), false);
        appendJsonField(json, "teamProfileUrl", club.getTeamProfileUrl(), false);
        appendJsonField(json, "teamCalendarUrl", club.getTeamCalendarUrl(), false);
        appendJsonField(json, "matchTime", club.getMatchTime(), false);
        appendJsonField(json, "matchVenue", club.getMatchVenue(), false);
        appendJsonField(json, "trainingDays", club.getTrainingDays(), false);
        appendJsonField(json, "trainingTime", club.getTrainingTime(), false);
        appendJsonField(json, "trainingVenue", club.getTrainingVenue(), false);
        removeTrailingComma(json);
        json.append("}");
        return json.toString();
    }

    private void appendJsonField(StringBuilder json, String key, String value, boolean required) {
        if (value == null && !required) {
            return;
        }
        json.append("\n    \"")
            .append(escapeJson(key))
            .append("\": ");
        if (isNumeric(value)) {
            json.append(value);
        } else if (value == null) {
            json.append("null");
        } else {
            json.append("\"").append(escapeJson(value)).append("\"");
        }
        json.append(",");
    }

    private void removeTrailingComma(StringBuilder json) {
        int lastComma = json.lastIndexOf(",");
        if (lastComma >= 0) {
            json.deleteCharAt(lastComma);
        }
        json.append("\n  ");
    }

    private boolean isNumeric(String value) {
        return value != null && value.matches("-?\\d+");
    }

    private String nullableNumber(Integer value) {
        return value == null ? null : String.valueOf(value);
    }

    private String escapeJson(String value) {
        return value
            .replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\n", "\\n");
    }

    private String buildHelp() {
        return "Buscador de clubs de futbol de Catalunya a partir de la FCF.\n"
            + "\nÚs:\n"
            + "  mvn -q exec:java -Dexec.mainClass=dam.m6.uf2.FootballClubSearchCli "
            + "-Dexec.args=\"--query gava --category segona-catalana --include-details --format json\"\n"
            + "\nOpcions:\n"
            + "  --query <text>           Filtre pel nom del club.\n"
            + "  --category <slug>        lliga-elit | primera-catalana | segona-catalana | tercera-catalana.\n"
            + "  --group <n>              Filtra per grup.\n"
            + "  --season <codi>          Temporada FCF, per defecte 2526.\n"
            + "  --limit <n>              Limita el nombre de resultats.\n"
            + "  --include-details        Extreu camp i horaris de la fitxa del club.\n"
            + "  --format <text|json>     Format de sortida, per defecte text.\n"
            + "  --help                   Mostra aquesta ajuda.\n";
    }

    private static final class CliOptions {
        private String season = DEFAULT_SEASON;
        private String query = "";
        private EnumSet<FootballCompetition> competitions = EnumSet.noneOf(FootballCompetition.class);
        private Set<Integer> groups = new LinkedHashSet<>();
        private boolean includeDetails = false;
        private int limit = 0;
        private String format = "text";
        private boolean help = false;
    }
}
