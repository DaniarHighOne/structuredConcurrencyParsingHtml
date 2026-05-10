package kz.fcb.echo.core.htmlpagesfetchingunit.service.impl;


import kz.fcb.echo.core.htmlpagesfetchingunit.domain.FetchRequestDTO;
import kz.fcb.echo.core.htmlpagesfetchingunit.domain.FetchResultDTO;
import kz.fcb.echo.core.htmlpagesfetchingunit.exceptions.FetchException;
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
                   r -> {
                       Thread t = Executors.defaultThreadFactory().newThread(r);
                       t.setName("selenium-pool-" + t.threadId());
                       t.setDaemon(true);
                       return t;
                   },
                    new ThreadPoolExecutor.AbortPolicy()

        );
    }


    @Override
    public FetchResultDTO fetch(FetchRequestDTO request) {
        log.info("Start virtual threads task for fetching URL: {}", request.getUrl());

        try (var scope = new StructuredTaskScope.ShutdownOnSuccess<FetchResultDTO>()) {
            //fork all strategies concurrently
            scope.fork(() -> executeStrategy(
                    new FetchRequestDTO(request.getId(), request.getUrl(),
                            false,false)));
            scope.fork(() -> executeStrategy(
                    new FetchRequestDTO(request.getId(), request.getUrl(),
                            true,false)));
            scope.fork(() -> executeStrategy(
                    new FetchRequestDTO(request.getId(), request.getUrl(),
                            false, true)));

            scope.joinUntil(Instant.now().plus(TASK_TIMEOUT));

            FetchResultDTO parseResult = scope.result();
            log.info("Winning startegy completed for url: {}", request.getUrl());
            return parseResult;
        } catch (TimeoutException e) {
            log.error("All strategies timed out after {} , for url: {} ",
                    TASK_TIMEOUT.toSeconds(), request.getUrl());
        } catch (ExecutionException ex) {
            log.error("All strategies failed for url {} ", request.getUrl(), ex.getCause());
            throw new FetchException(STR."All strategies failed for url: {}\{request.getUrl()}", ex.getCause());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Fetch interrupted for url: {}", request.getUrl());
            throw new FetchException(STR."Fetch interrupted for url: {}\{request.getUrl()}", e);
        }
        return null;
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
