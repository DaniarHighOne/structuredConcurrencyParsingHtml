package kz.fcb.echo.core.htmlpagesfetchingunit.service.impl;

import kz.fcb.echo.core.htmlpagesfetchingunit.domain.FetchRequestDTO;
import kz.fcb.echo.core.htmlpagesfetchingunit.domain.FetchResultDTO;
import kz.fcb.echo.core.htmlpagesfetchingunit.service.FetchService;
import kz.fcb.echo.core.htmlpagesfetchingunit.service.ProxyService;
import lombok.extern.slf4j.Slf4j;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.time.Duration;
import java.time.ZonedDateTime;


@Service
@Slf4j
public class OkFetchServiceImpl implements FetchService {

    private final OkHttpClient client;
    private final ProxyService proxyService;//TODO list of beans

    public OkFetchServiceImpl(OkHttpClient client, ProxyService proxyService) {
        this.client = client;
        this.proxyService = proxyService;
    }

    private static final String[] USER_AGENTS = {"Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/123.0.0.0 Safari/537.36",
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:124.0) Gecko/20100101 Firefox/124.0",
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/123.0.0.0 Safari/537.36 Edg/123.0.2420.81",
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/123.0.0.0 Safari/537.36 OPR/109.0.0.0",
            "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/123.0.0.0 Safari/537.36",
            "Mozilla/5.0 (Macintosh; Intel Mac OS X 14.4; rv:124.0) Gecko/20100101 Firefox/124.0",
            "Mozilla/5.0 (Macintosh; Intel Mac OS X 14_4_1) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/17.4.1 Safari/605.1.15",
            "Mozilla/5.0 (Macintosh; Intel Mac OS X 14_4_1) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/123.0.0.0 Safari/537.36 OPR/109.0.0.0",
            "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/123.0.0.0 Safari/537.36",
            "Mozilla/5.0 (X11; Linux i686; rv:124.0) Gecko/20100101 Firefox/124.0"};

    @Override
    public FetchResultDTO fetch(FetchRequestDTO requestDTO) {
        log.info("Fetching request: {}", requestDTO);
        var resultDTO = new FetchResultDTO();
        resultDTO.setUrl(requestDTO.getUrl());
        //resultDTO.setRequest(requestDTO);

        OkHttpClient requestClient;
        if (requestDTO.isProxyUsage()){
            var proxyHolder = this.proxyService.getProxy();
            requestClient = client.newBuilder()
                    .proxy(proxyHolder.proxy())
                    .build();
            resultDTO.setProxyHolder(proxyHolder);
        } else requestClient = this.client;

        String userAgent = getRandomUserAgent();

        resultDTO.setUserAgent(userAgent);

        Request request = new Request.Builder()
                .get()
                .url(requestDTO.getUrl())
                .addHeader("User-Agent", userAgent)
                .addHeader("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,image/webp,*/*;q=0.8")
                .build();

        log.debug("OkHttp request: {}", request);

        resultDTO.setId(requestDTO.getId());
        log.debug("Request ID: {}", resultDTO.getId());
        resultDTO.setStarted(ZonedDateTime.now());

        try(Response response = requestClient.newCall(request).execute()) {
            log.debug("OkHttp response: {}", response);
            String effectiveUrl = response.request().url().toString();
            if (!effectiveUrl.equals(requestDTO.getUrl())){
                log.warn("Effective URL: {} is not equal to requested URL: {}", effectiveUrl, requestDTO.getUrl());
                resultDTO.setUrl(effectiveUrl);
                log.info("Html page URL: {} is used", resultDTO.getUrl());
            }
            resultDTO.setStatusCode(response.code());
            resultDTO.setContentType(response.headers().get("Content-Type"));
            if (response.body() != null)
                resultDTO.setBody(response.body().string());

        } catch (IOException ex) {
            log.error("Error while fetching: {}", requestDTO, ex);
            resultDTO.setException(ex);
        }
        resultDTO.setCompleted(ZonedDateTime.now());

        log.debug("Request for {} took {} millisec",
                requestDTO.getUrl(), Duration.between(resultDTO.getStarted(), resultDTO.getCompleted()).toMillis());
        //log.info("Fetched response: {}", resultDTO);

        return resultDTO;
    }

    private String getRandomUserAgent() {
        return USER_AGENTS[new java.util.Random().nextInt(USER_AGENTS.length)];
    }

    @Override
    public boolean supportsRendering() {
        return false;
    }

    @Override
    public boolean supportsProxy() {
        return true;
    }
}
