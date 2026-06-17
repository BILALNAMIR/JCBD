package dam.m6.uf2;

import java.io.IOException;

public interface HtmlFetcher {
    String fetch(String url) throws IOException;
}
