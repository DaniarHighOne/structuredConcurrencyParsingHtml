package kz.fcb.echo.core.htmlpagesfetchingunit.utils;


import com.google.common.net.InternetDomainName;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.validator.routines.UrlValidator;

import java.net.URI;

@Slf4j
public class URLProcessing {

    private static final UrlValidator URL_VALIDATOR = new UrlValidator();

    public static boolean isValidUrl(String url){
        boolean isValid = URL_VALIDATOR.isValid(url);
        log.debug("URL: {} is valid: {}", url, isValid);
        return isValid;
    }


    public static String extractTopLevelDomain(String url) {
        String host = URI.create(url).getHost();
        String topLevelDomain = InternetDomainName.from(host).topPrivateDomain().toString();
        log.debug("Extracted top level domain {} from url: {}", topLevelDomain, url);
        return topLevelDomain;
    }

    public static String extractFullDomain(String url) {
        String host = URI.create(url).getHost();
        String subdomain = host.replaceFirst("^www3?\\.", "");
        log.debug("Extracted full domain {} from url: {}", subdomain, url);
        return subdomain;
    }
}
