package kz.fcb.echo.core.htmlpagesfetchingunit.service.impl;

import kz.fcb.echo.core.htmlpagesfetchingunit.domain.FetchRequestDTO;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@Slf4j
@SpringBootTest
class StructConcurrencyFetchServiceTest {

    @Autowired
    private StructConcurrencyFetchService structConcurrencyFetch;


    @Test
    void fetchWithStructConcurrencyImpl() throws Exception {

        String url = "https://www.washingtonpost.com/politics/2025/10/08/trump-israel-gaza-peace-deal-hamas/";
        FetchRequestDTO structRequest = new FetchRequestDTO("",url, true, true);

        var result = this.structConcurrencyFetch.fetch(structRequest);
        log.info("result: {}", result);

        assertNotNull(result, "Result dto should not be null");

        //test for link extracts
        String payload = result.getBody();
        log.info("Payload: {}", payload);


    }

    @Test
    void supportsRendering() {
    }

    @Test
    void supportsProxy() {
    }
}