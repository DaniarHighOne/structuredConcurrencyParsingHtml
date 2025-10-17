package kz.fcb.echo.core.htmlpagesfetchingunit.service.impl;

import kz.fcb.echo.core.htmlpagesfetchingunit.domain.FetchRequestDTO;
import kz.fcb.echo.core.htmlpagesfetchingunit.service.FetchService;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.Set;
import java.util.concurrent.StructuredTaskScope;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("bot-farm-proxy")
@Slf4j
class OkFetchServiceImplTest {

    @Qualifier("okFetchServiceImpl")
    @Autowired
    FetchService fetchService;



    @Test
    void fetchHtmlWithOkHttpTest() throws Exception {

        String url = "https://www.washingtonpost.com";

        FetchRequestDTO OkReq = new FetchRequestDTO("",url, true, false);
        var result = fetchService.fetch(OkReq);
        log.info("OkHttp result: {}", result);

        String payload = result.getBody();
        log.info("OkHttp response payload: {}", payload);

    }

    @Test
    void testPreviewFeature() {
        try (var scope = new StructuredTaskScope.ShutdownOnSuccess<String>()) {
            scope.fork(() -> "OK");
            scope.join();
            log.info("strcut works ok");
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }
}