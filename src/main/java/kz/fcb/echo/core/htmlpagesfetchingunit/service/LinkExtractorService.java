package kz.fcb.echo.core.htmlpagesfetchingunit.service;

import java.util.Set;

public interface LinkExtractorService {

    Set<String> extractLinks(String html, String baseUrl);
}
