package kz.fcb.echo.core.htmlpagesfetchingunit.controller;


import io.swagger.v3.oas.annotations.tags.Tag;
import kz.fcb.echo.core.htmlpagesfetchingunit.domain.FetchRequestDTO;
import kz.fcb.echo.core.htmlpagesfetchingunit.domain.FetchResultDTO;
import kz.fcb.echo.core.htmlpagesfetchingunit.service.FetchService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("api/v1/fetch")
@Tag(name= "HTML page fetch management", description = "Fetch testing endpoint")
public class FetchController {

    private final FetchService okHttpFetchService;
    private final FetchService seleniumFetchService;
    private final FetchService structConcurrencyFetchService;
    //private final LinkExtractorService linkService;

    public FetchController(
            @Qualifier("okFetchServiceImpl") FetchService okHttpFetchService,
            @Qualifier("seleniumFetchServiceImpl") FetchService seleniumFetchService,
            @Qualifier("StructConcurrencyFetchService") FetchService structConcurrencyFetchService) {
        this.okHttpFetchService = okHttpFetchService;
        this.seleniumFetchService = seleniumFetchService;
        this.structConcurrencyFetchService = structConcurrencyFetchService;
        //this.linkService = linkService;
    }

    @PostMapping("/concurrent")
    public FetchResultDTO fetchWithStructuredConcurrency (@RequestBody FetchRequestDTO requestDTO) {
        log.info("Using structured concurrency for request: {}", requestDTO);
        return structConcurrencyFetchService.fetch(requestDTO);
    }



    @PostMapping
    public FetchResultDTO fetch(@RequestBody FetchRequestDTO requestDTO) {
        log.info("Received fetch request: {}", requestDTO);

        FetchService selectedService= requestDTO.isRender() ? seleniumFetchService : okHttpFetchService;

        log.info("Using {} service for request",
                requestDTO.isRender() ? "Selenium" : "OkHttp");
        return selectedService.fetch(requestDTO);
    }

    @PostMapping("/okhttp")
    public FetchResultDTO fetchWithOkHttp(@RequestBody FetchRequestDTO requestDTO) {
        log.info("Using OkHttp service for request: {}", requestDTO);
        return okHttpFetchService.fetch(requestDTO);
    }

    @PostMapping("/selenium")
    public FetchResultDTO fetchWithSelenium(@RequestBody FetchRequestDTO requestDTO) {
        log.info("Use selenium service for request: {}", requestDTO);
        return seleniumFetchService.fetch(requestDTO);
    }

}
