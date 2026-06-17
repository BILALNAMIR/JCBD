package dam.m6.uf2;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FootballClubSearchServiceTest {

    @Test
    void parsesClassificationRowsWithCoefficient() throws IOException {
        String url = "https://www.fcf.cat/classificacio/2526/futbol-11/lliga-elit/grup-1";
        Map<String, String> pages = new HashMap<>();
        pages.put(url, "<html><body>"
            + "<table class='fcftable-e'><tbody>"
            + "<tr>"
            + "<td>1</td>"
            + "<td class='tc pr-0'><a href='https://www.fcf.cat/equip/2526/elit/san-juan-at-de-montcada-ue-a'>"
            + "<img src='shield.png'></a></td>"
            + "<td class='tl detallada'><a href='https://www.fcf.cat/calendari-equip/2526/elit/san-juan-at-de-montcada-ue-a'>"
            + "SAN JUAN AT. DE MONTCADA,U.E. A</a></td>"
            + "<td class='tl resumida'><a href='https://www.fcf.cat/calendari-equip/2526/futbol-11/lliga-elit/grup-1/san-juan-at-de-montcada-ue-a'>"
            + "SAN JUAN AT. DE MONTCADA,U.E. A</a></td>"
            + "<td class='tc'>55</td>"
            + "<td class='tc'>2</td>"
            + "<td class='tc resumida p-r'></td>"
            + "<td class='tc resumida'>30</td>"
            + "<td class='tc resumida'>17</td>"
            + "<td class='tc resumida'>4</td>"
            + "<td class='tc resumida'>9</td>"
            + "<td class='tc detallada'>15</td>"
            + "<td class='tc detallada'>10</td>"
            + "<td class='tc detallada'>2</td>"
            + "<td class='tc detallada'>3</td>"
            + "<td class='tc detallada'>15</td>"
            + "<td class='tc detallada'>7</td>"
            + "<td class='tc detallada'>2</td>"
            + "<td class='tc detallada'>6</td>"
            + "<td class='tc'>55</td>"
            + "<td class='tc'>47</td>"
            + "<td class='tc d-n_ml'><div>G G G</div></td>"
            + "<td class='d-n_ml tc'>0</td>"
            + "</tr>"
            + "</tbody></table>"
            + "</body></html>");

        FootballClubSearchService service = new FootballClubSearchService(new FakeHtmlFetcher(pages));
        FootballClubSearchRequest request = new FootballClubSearchRequest(
            "2526",
            "san juan",
            EnumSet.of(FootballCompetition.LLIGA_ELIT),
            Collections.singleton(1),
            false,
            0
        );

        List<FootballClubInfo> clubs = service.search(request);

        assertEquals(1, clubs.size());
        assertEquals("SAN JUAN AT. DE MONTCADA,U.E. A", clubs.get(0).getName());
        assertEquals(1, clubs.get(0).getPosition());
        assertEquals(55, clubs.get(0).getPoints());
        assertEquals(2, clubs.get(0).getCoefficient());
        assertEquals(30, clubs.get(0).getMatchesPlayed());
        assertEquals(55, clubs.get(0).getGoalsFor());
        assertEquals("https://www.fcf.cat/equip/2526/elit/san-juan-at-de-montcada-ue-a",
            clubs.get(0).getTeamProfileUrl());
    }

    @Test
    void extractsTeamProfileDetails() throws IOException {
        String classificationUrl = "https://www.fcf.cat/classificacio/2526/futbol-11/tercera-catalana/grup-10";
        String profileUrl = "https://www.fcf.cat/equip/2526/3cat/espluguenc-cfa-b";
        Map<String, String> pages = new HashMap<>();
        pages.put(classificationUrl, "<html><body>"
            + "<table class='fcftable-e'><tbody>"
            + "<tr>"
            + "<td>1</td>"
            + "<td class='tc pr-0'><a href='" + profileUrl + "'><img src='shield.png'></a></td>"
            + "<td class='tl detallada'><a href='https://www.fcf.cat/calendari-equip/2526/3cat/espluguenc-cfa-b'>"
            + "ESPLUGUENC, C.F.A. B</a></td>"
            + "<td class='tl resumida'><a href='https://www.fcf.cat/calendari-equip/2526/futbol-11/tercera-catalana/grup-10/espluguenc-cfa-b'>"
            + "ESPLUGUENC, C.F.A. B</a></td>"
            + "<td class='tc'>70</td>"
            + "<td class='tc resumida p-r'></td>"
            + "<td class='tc resumida'>28</td>"
            + "<td class='tc resumida'>21</td>"
            + "<td class='tc resumida'>7</td>"
            + "<td class='tc resumida'>0</td>"
            + "<td class='tc detallada'>14</td>"
            + "<td class='tc detallada'>10</td>"
            + "<td class='tc detallada'>4</td>"
            + "<td class='tc detallada'>0</td>"
            + "<td class='tc detallada'>14</td>"
            + "<td class='tc detallada'>11</td>"
            + "<td class='tc detallada'>3</td>"
            + "<td class='tc detallada'>0</td>"
            + "<td class='tc'>93</td>"
            + "<td class='tc'>25</td>"
            + "<td class='tc d-n_ml'><div>G G G</div></td>"
            + "<td class='d-n_ml tc'>0</td>"
            + "</tr>"
            + "</tbody></table>"
            + "</body></html>");
        pages.put(profileUrl, "<html><body>"
            + "<table class='fcftable'>"
            + "<thead><tr><th>Altres Dades</th></tr></thead>"
            + "<tbody>"
            + "<tr class='subth'><td>Horari i Lloc de Partits</td></tr>"
            + "<tr><td><span class='apexbold'>Horari: </span>18:00h</td></tr>"
            + "<tr><td><span class='apexbold'>Terreny de Joc: </span>CAMP MUNICIPAL TEST</td></tr>"
            + "<tr class='subth'><td>Horari i Lloc d'Entrenament</td></tr>"
            + "<tr><td><span class='apexbold'>Dia: </span> Dimarts Dijous </td></tr>"
            + "<tr><td><span class='apexbold'>Horari: </span>20:30h</td></tr>"
            + "<tr><td><span class='apexbold'>Terreny d'Entrenament: </span>CAMP ANNEX TEST</td></tr>"
            + "</tbody></table>"
            + "</body></html>");

        FootballClubSearchService service = new FootballClubSearchService(new FakeHtmlFetcher(pages));
        FootballClubSearchRequest request = new FootballClubSearchRequest(
            "2526",
            "espluguenc",
            EnumSet.of(FootballCompetition.TERCERA_CATALANA),
            Collections.singleton(10),
            true,
            0
        );

        List<FootballClubInfo> clubs = service.search(request);

        assertEquals(1, clubs.size());
        assertEquals("18:00h", clubs.get(0).getMatchTime());
        assertEquals("CAMP MUNICIPAL TEST", clubs.get(0).getMatchVenue());
        assertEquals("Dimarts Dijous", clubs.get(0).getTrainingDays());
        assertEquals("20:30h", clubs.get(0).getTrainingTime());
        assertEquals("CAMP ANNEX TEST", clubs.get(0).getTrainingVenue());
    }

    private static final class FakeHtmlFetcher implements HtmlFetcher {
        private final Map<String, String> pages;

        private FakeHtmlFetcher(Map<String, String> pages) {
            this.pages = pages;
        }

        @Override
        public String fetch(String url) {
            if (!pages.containsKey(url)) {
                throw new IllegalArgumentException("URL no preparada en el test: " + url);
            }
            return pages.get(url);
        }
    }
}
