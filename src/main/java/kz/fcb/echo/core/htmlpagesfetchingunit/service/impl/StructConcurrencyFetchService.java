package kz.fcb.echo.core.htmlpagesfetchingunit.service.impl;


import kz.fcb.echo.core.htmlpagesfetchingunit.domain.FetchRequestDTO;
import kz.fcb.echo.core.htmlpagesfetchingunit.domain.FetchResultDTO;
import kz.fcb.echo.core.htmlpagesfetchingunit.service.FetchService;
import kz.fcb.echo.core.htmlpagesfetchingunit.service.SeedsPayloadService;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

@Service("StructConcurrencyFetchService")
@Slf4j
public class StructConcurrencyFetchService implements FetchService {

    private final FetchService okHttpFetchService;
    private final FetchService seleniumFetchService;
    //private final SeedsPayloadService seedsPayloadService;
    private static final Duration TASK_TIMEOUT = Duration.ofSeconds(30);
    private final ExecutorService virtualExecutor;
    private final ExecutorService seleniumExecutor;


    public StructConcurrencyFetchService(@Qualifier("okFetchServiceImpl") FetchService okHttpFetchService,
                                         @Qualifier("seleniumFetchServiceImpl") FetchService seleniumFetchService,
                                         SeedsPayloadService seedsPayloadService) {
        this.okHttpFetchService = okHttpFetchService;
        this.seleniumFetchService = seleniumFetchService;
        //this.seedsPayloadService = seedsPayloadService;
        this.virtualExecutor = Executors.newVirtualThreadPerTaskExecutor();
        //dedicated bounded pool for selenium jobs
        this.seleniumExecutor = new ThreadPoolExecutor(
                2, 5,
                60L, TimeUnit.SECONDS,
                new LinkedBlockingQueue<>(100),
                new ThreadFactory() {
                    private final ThreadFactory df = Executors.defaultThreadFactory();
                    @Override
                    public Thread newThread(@NotNull Runnable r) {
                        Thread t = df.newThread(r);
                        t.setName("selenium-pool-" + t.getId());
                        t.setDaemon(true);
                        return t;
                    }
                },
                new ThreadPoolExecutor.AbortPolicy() //fail fast pattern when saturated
        );
    }


    @Override
    public FetchResultDTO fetch(FetchRequestDTO request) {
        log.info("Start virtual threads task for fetching URL: {}", request.getUrl());

        //try okhttp without proxy in order to hold load on proxy servers
        FetchRequestDTO okHttpNoProxy = new FetchRequestDTO(request.getId(), request.getUrl(), false, false);
        FetchResultDTO result = tryStrategy(okHttpNoProxy, "OkHttp strategy with no proxy!",false);
        if (result != null) {
            return result;
        }

        //okHttp with proxy if prevoius strategy failed
        FetchRequestDTO okHttpWithProxy = new FetchRequestDTO(request.getId(), request.getUrl(), true, false);
        result = tryStrategy(okHttpWithProxy, "OkHttp strategy with proxy!",false);
        if (result != null) {
            return result;
        }

        //selenium strategy
        FetchRequestDTO seleniumNoProxy = new FetchRequestDTO(request.getId(), request.getUrl(), false, true);
        result = tryStrategy(seleniumNoProxy, "Selenium strategy with no proxy!", true);
        if (result != null) {
            return result;
        }
        // Step 4: Try Selenium WITH proxy (heaviest strategy) - optional
        // Uncomment if needed:
        // FetchRequestDTO seleniumWithProxy = new FetchRequestDTO(request.url(), true, true);
        // result = tryStrategy(seleniumWithProxy, "Selenium with proxy");
        // if (result != null) {
        //     return result;
        // }

        //all strategies failed logging
        log.error("All strategies failed for url: {}", request.getUrl());
        throw new RuntimeException("No content while fetching, check url " + request.getUrl());
    }

    private FetchResultDTO tryStrategy(FetchRequestDTO strategy, String strategyName, boolean useSeleniumExecutor) {
        log.info("Trying strategy {} for URL: {}", strategyName, strategy.getUrl());

        try {
            ExecutorService executor = useSeleniumExecutor ? seleniumExecutor : virtualExecutor;

            CompletableFuture<FetchResultDTO> future = CompletableFuture.supplyAsync(
                    () -> executeStrategy(strategy),
                    executor
            );
            FetchResultDTO result = future.get(TASK_TIMEOUT.toSeconds(), TimeUnit.SECONDS);

            if (isValidResult(result)) {
                log.info("Strategy {} succeeded for URL: {}", strategyName, strategy.getUrl());
                return result;
            } else {
                log.warn("Strategy {} returned invalid result for URL: {}", strategyName, strategy.getUrl());
                return null;
            }

        } catch (TimeoutException e) {
            log.warn("Strategy timeout after {} seconds : {} for URL {}", TASK_TIMEOUT.toSeconds(), strategyName, strategy.getUrl());
            return null;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("Strategy interrupted {} for URL: {}", strategyName, strategy.getUrl());
            return null;
        } catch (ExecutionException e) {
            log.warn("Strategy failed {} for URL {}, Error: {}", strategyName, strategy.getUrl(), e.getMessage());
            return null;
        } catch (Exception e) {
            log.warn("Strategy Unexpected error {} for URL {}, Error: {}", strategyName, strategy.getUrl(), e.getMessage());
            return null;
        }

    }

    private FetchResultDTO executeStrategy(FetchRequestDTO requestDTO) {
        log.info("Executing task with such parameters: URL {}, Proxy: {}, Render: {}",
                requestDTO.getUrl(), requestDTO.isProxyUsage(), requestDTO.isRender());

        //check task on cancelling
        if(Thread.interrupted()){
            log.info("Strategy cancelled before start - URL {}, Proxy: {}, Render: {}",
                    requestDTO.getUrl(), requestDTO.isProxyUsage(), requestDTO.isRender());
            throw new CancellationException("Task cancelled");
        }
        try {
            FetchService selectedService = requestDTO.isRender() ? seleniumFetchService : okHttpFetchService;

            FetchResultDTO resultDTO = selectedService.fetch(requestDTO);

            if(isValidResult(resultDTO)){
                log.info("Strategy succeeded - URL: {}, Proxy: {}, Render: {}",
                        requestDTO.getUrl(), requestDTO.isProxyUsage(), requestDTO.isRender());
                return resultDTO;
            } else {
                log.warn("Strategy returned invalid result - URL: {}, Proxy: {}, Render: {}",
                        requestDTO.getUrl(), requestDTO.isProxyUsage(), requestDTO.isRender());
                throw new RuntimeException("Strategy returned invalid result");
            }
        } catch (Exception ex) {
            log.error("Fetching failed - URL: {}, Proxy: {}, Render: {}, Error: {}",
                    requestDTO.getUrl(), requestDTO.isProxyUsage(), requestDTO.isRender(), ex.getMessage());
            throw new RuntimeException("Fetching failed", ex);
        }


    }

    private boolean isValidResult(FetchResultDTO resultDTO) {
        return resultDTO != null
                && resultDTO.getBody() != null
                && !resultDTO.getBody().trim().isEmpty();
                //&& resultDTO.getStatusCode() == 200;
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
