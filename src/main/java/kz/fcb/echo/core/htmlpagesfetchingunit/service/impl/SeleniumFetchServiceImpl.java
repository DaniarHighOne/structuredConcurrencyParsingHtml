package kz.fcb.echo.core.htmlpagesfetchingunit.service.impl;


import io.micrometer.common.util.StringUtils;
import kz.fcb.echo.core.htmlpagesfetchingunit.domain.FetchRequestDTO;
import kz.fcb.echo.core.htmlpagesfetchingunit.domain.FetchResultDTO;
import kz.fcb.echo.core.htmlpagesfetchingunit.service.FetchService;
import kz.fcb.echo.core.htmlpagesfetchingunit.service.ProxyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.openqa.selenium.PageLoadStrategy;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.firefox.FirefoxProfile;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Proxy;
import java.time.Duration;
import java.time.ZonedDateTime;
import java.util.Random;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Service
@Slf4j
@RequiredArgsConstructor
public class SeleniumFetchServiceImpl implements FetchService {

    @Value("${selenium.page.load.timeout.seconds}")
    private int pageLoadTimeout;

    @Value("${selenium.script.timeout.seconds}")
    private int scriptTimeout;

    @Value("${selenium.implicit.wait.seconds}")
    private int implicitWaitTimeout;

    @Value("${selenium.headless}")
    private boolean isHeadless;

    @Value("${selenium.retry.count}")
    private int maxRetries;

    private final ProxyService proxyService;
    private final OkHttpClient okHttpClient;
    private final ExecutorService lightWeightExecutor = Executors.newVirtualThreadPerTaskExecutor();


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
    public FetchResultDTO fetch(FetchRequestDTO request) {

        var resultDTO = new FetchResultDTO();
        //resultDTO.setRequest(request);

        if (request == null || StringUtils.isBlank(request.getUrl())) {
            throw new IllegalArgumentException("Request is null or url is blank");
        }

        ProxyService.ProxyHolder proxyHolder;

        //need to activate proxy if it's true in requestDto same operation was at OKFetchServiceImpl
        if (request.isProxyUsage()) {
            proxyHolder = this.proxyService.getProxy();
            resultDTO.setProxyHolder(proxyHolder);
        } else {
            proxyHolder = null;
        }


        for (int attempt = 0; attempt < maxRetries; attempt++) {
            WebDriver driver = null;

            try {
                log.info("Attempt {} for fetching {}", attempt + 1, request.getUrl());

                driver = createWebDriver(proxyHolder);

                driver.manage().timeouts()
                        .pageLoadTimeout(Duration.ofSeconds(pageLoadTimeout))
                        .scriptTimeout(Duration.ofSeconds(scriptTimeout))
                        .implicitlyWait(Duration.ofSeconds(implicitWaitTimeout));
                log.info("Set driver timeouts ");

                long startTime = System.currentTimeMillis();
                driver.get(request.getUrl());
                long duration = System.currentTimeMillis() - startTime;

                String pageSource = driver.getPageSource();
                String finalUrl = driver.getCurrentUrl();

                CompletableFuture<Integer> statusFuture = CompletableFuture.supplyAsync(
                        () -> getStatusCodeFromOkHttp(finalUrl, proxyHolder),
                        lightWeightExecutor
                );
                try {
                    resultDTO.setStatusCode(statusFuture.get(5, java.util.concurrent.TimeUnit.SECONDS));
                } catch (Exception ignored) {
                    log.debug("Status code fetch timed out/failed for URL: {}", finalUrl);
                    resultDTO.setStatusCode(0);
                }

                log.info("Fetched page source in {} ms", duration);

                if (pageSource != null) {
                    resultDTO.setBody(pageSource);
                }
                resultDTO.setId(request.getId());
                log.info("Request ID: {}", resultDTO.getId());
                resultDTO.setCompleted(ZonedDateTime.now());
                resultDTO.setUrl(finalUrl);
//                resultDTO.setStatusCode(getStatusCodeFromOkHttp(finalUrl, proxyHolder));
                log.info("Status code of URL: {} is {}", resultDTO.getUrl(), resultDTO.getStatusCode());
                return resultDTO;


            } catch (Exception ex) {
                log.error("Error while fetching: {}", request, ex);
                try {
                    Thread.sleep(150L * (attempt + 1));
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    log.error("Interrupted while waiting for retry", ie);
                    break;
                }
            } finally {
                if (driver != null) {
                    driver.quit();
                }
            }
        }

        resultDTO.setException(null);
        return resultDTO;
    }

    private int getStatusCodeFromOkHttp(String finalUrl, ProxyService.ProxyHolder proxyHolder) {
        try {
            OkHttpClient clientToUse = this.okHttpClient;

            //create a client with proxy if needed
            if (proxyHolder != null) {
                clientToUse = getStatusWithProxy(proxyHolder);
            }

            Request statusRequest = new Request.Builder()
                    .url(finalUrl)
                    .head()
                    .header("User-Agent", getRandomUserAgents())
                    .build();

            try (Response response = clientToUse.newCall(statusRequest).execute()) {
                int seleniumStatusCode = response.code();
                log.info("Get status code {} for URL: {}", seleniumStatusCode, finalUrl);
                return seleniumStatusCode;
            }
        } catch (IOException ex) {
            log.warn("Failed to get selenium request status code for URL: {} with error: {}", finalUrl, ex.getMessage());
            return 0;
        }
    }

    private OkHttpClient getStatusWithProxy(ProxyService.ProxyHolder proxyHolder) {
        OkHttpClient.Builder proxyRequestBuilder = this.okHttpClient.newBuilder();

        Proxy javaProxy = proxyHolder.proxy();
        if (javaProxy.address() instanceof InetSocketAddress) {
            proxyRequestBuilder.proxy(javaProxy);
        }

        //add auth if proxy has creds
        if (proxyHolder.username() != null && proxyHolder.password() != null){
            proxyRequestBuilder.proxyAuthenticator((route, response) -> {
                String creds = okhttp3.Credentials.basic(proxyHolder.username(), proxyHolder.password());
                return response.request().newBuilder()
                        .header("Proxy-Authorization", creds)
                        .build();
            });
        }
        return proxyRequestBuilder.build();

    }

    private WebDriver createWebDriver(ProxyService.ProxyHolder proxyHolder) {
        FirefoxProfile profile = new FirefoxProfile();
        FirefoxOptions options = new FirefoxOptions();
        String userAgent = getRandomUserAgents();

        //enable js and implicit
        profile.setPreference("javascript.enabled", true);
        profile.setPreference("general.useragent.override",userAgent); //TODO make user agent list for rotatting

        //configure proxy on web driver
        if (proxyHolder != null ) {
            configureProxy(profile, options, proxyHolder);
        }
        log.info("Request without proxy so PROXY UNUSED!");

        options.setAcceptInsecureCerts(true);

        options.setPageLoadStrategy(PageLoadStrategy.EAGER);

        if (isHeadless) {
            options.addArguments("--headless=new");
        }

        // Optional: disable images, CSS for speed (if you don’t need them)
        profile.setPreference("permissions.default.image", 2);
        profile.setPreference("dom.ipc.plugins.enabled.libflashplayer.so", false);
        profile.setPreference("media.autoplay.default", 5);
        profile.setPreference("dom.webnotifications.enabled", false);

        // Optional: disable logging noise
        options.addArguments("--log-level=error");
        //options.addArguments("--silent");
        options.setProfile(profile);

        log.info("Creating WebDriver with options: {}", options);

        return new FirefoxDriver(options);
    }

    private void configureProxy(FirefoxProfile profile, FirefoxOptions options,
                                ProxyService.ProxyHolder proxyHolder) {
        Proxy javaProxy = proxyHolder.proxy();
        if (javaProxy.address() instanceof InetSocketAddress socketAddress) {
            String host = socketAddress.getHostString();
            int port = socketAddress.getPort();

            log.info("Configuring proxy: {}:{}", host, port);

//
//            options.setProxy(seleniumProxy);
            profile.setPreference("network.proxy.type", 1);
            profile.setPreference("network.proxy.http", host);
            profile.setPreference("network.proxy.http_port", port);
            profile.setPreference("signon.autologin.proxy", true);
            profile.setPreference("network.proxy.ssl", host);
            profile.setPreference("network.proxy.ssl_port", port);

            profile.setPreference("network.proxy.share_proxy_settings", true);

            //options.setProxy(seleniumProxy);
            options.setProfile(profile);

        }
    }

    private String getRandomUserAgents() {
        return USER_AGENTS[new Random().nextInt(USER_AGENTS.length)];
    }

    @Override
    public boolean supportsRendering() {
        return true;
    }

    @Override
    public boolean supportsProxy() {
        return true;
    }
}
