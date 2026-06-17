package dam.m6.uf2;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public enum FootballCompetition {
    LLIGA_ELIT("lliga-elit", "Lliga Elit", 1),
    PRIMERA_CATALANA("primera-catalana", "Primera Catalana", 3),
    SEGONA_CATALANA("segona-catalana", "Segona Catalana", 6),
    TERCERA_CATALANA("tercera-catalana", "Tercera Catalana", 18);

    private final String slug;
    private final String displayName;
    private final int groupCount;

    FootballCompetition(String slug, String displayName, int groupCount) {
        this.slug = slug;
        this.displayName = displayName;
        this.groupCount = groupCount;
    }

    public String getSlug() {
        return slug;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getGroupCount() {
        return groupCount;
    }

    public static EnumSet<FootballCompetition> allCompetitions() {
        return EnumSet.allOf(FootballCompetition.class);
    }

    public static FootballCompetition fromCliValue(String value) {
        String normalized = value.trim().toLowerCase(Locale.ROOT);
        for (FootballCompetition competition : values()) {
            if (competition.slug.equals(normalized)) {
                return competition;
            }
        }
        throw new IllegalArgumentException("Categoria desconeguda: " + value);
    }

    public List<String> buildClassificationUrls(String season, Set<Integer> requestedGroups) {
        List<String> urls = new ArrayList<>();
        for (int group = 1; group <= groupCount; group++) {
            if (requestedGroups.isEmpty() || requestedGroups.contains(group)) {
                urls.add(String.format(
                    "https://www.fcf.cat/classificacio/%s/futbol-11/%s/grup-%d",
                    season,
                    slug,
                    group
                ));
            }
        }
        return urls;
    }
}
