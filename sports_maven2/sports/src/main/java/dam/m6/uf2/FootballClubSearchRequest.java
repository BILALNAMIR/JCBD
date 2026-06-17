package dam.m6.uf2;

import java.util.Collections;
import java.util.EnumSet;
import java.util.LinkedHashSet;
import java.util.Set;

public class FootballClubSearchRequest {
    private final String season;
    private final String query;
    private final EnumSet<FootballCompetition> competitions;
    private final Set<Integer> groups;
    private final boolean includeDetails;
    private final int limit;

    public FootballClubSearchRequest(
        String season,
        String query,
        EnumSet<FootballCompetition> competitions,
        Set<Integer> groups,
        boolean includeDetails,
        int limit
    ) {
        this.season = season;
        this.query = query == null ? "" : query.trim();
        this.competitions = competitions.isEmpty()
            ? FootballCompetition.allCompetitions()
            : EnumSet.copyOf(competitions);
        this.groups = Collections.unmodifiableSet(new LinkedHashSet<>(groups));
        this.includeDetails = includeDetails;
        this.limit = limit;
    }

    public String getSeason() {
        return season;
    }

    public String getQuery() {
        return query;
    }

    public EnumSet<FootballCompetition> getCompetitions() {
        return EnumSet.copyOf(competitions);
    }

    public Set<Integer> getGroups() {
        return groups;
    }

    public boolean isIncludeDetails() {
        return includeDetails;
    }

    public int getLimit() {
        return limit;
    }
}
