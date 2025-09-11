package kz.fcb.echo.core.htmlpagesfetchingunit.service.impl;

import kz.fcb.echo.core.htmlpagesfetchingunit.service.LinkExtractorService;
import kz.fcb.echo.core.htmlpagesfetchingunit.utils.URLProcessing;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;

@Service
@Slf4j
public class LinkExtractorServiceImpl implements LinkExtractorService {


    @Override
    public Set<String> extractLinks(String html, String seedUrl) {

        Set<String> urls = new HashSet<>();
        log.debug("Extracting page URLs links from seed URL: {}", seedUrl);

        try {
            // links hierarchy parsing
            String topLevelDomains = URLProcessing.extractTopLevelDomain(seedUrl);

            var doc = Jsoup.parse(html);
            doc.setBaseUri(seedUrl);

            for (var e : doc.selectXpath("//a")) {
                String url = e.absUrl("href");
                log.debug("{} processing URL: {}", seedUrl, url);
                if (!URLProcessing.isValidUrl(url)) {
                    log.warn(" {} Invalid URL, skipping: {}", seedUrl,url);
                    continue;
                };
                var fullDomain = URLProcessing.extractFullDomain(url);
                if (!fullDomain.contains(topLevelDomains)) {
                    log.warn(" {} : rejected URL {} due to top level domain {} mismatch with full domain.subdomain {}",
                            seedUrl, url, topLevelDomains, fullDomain);
                    continue;
                }
                log.info("{} : extracted URL: {} ", seedUrl, url);
                urls.add(url);
            }
            return urls;

        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }
}
