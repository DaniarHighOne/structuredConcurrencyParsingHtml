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

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Slf4j
@ActiveProfiles("tor-proxy")
class SeleniumFetchServiceImplTest {

    @Qualifier("seleniumFetchServiceImpl")
    @Autowired
    SeleniumFetchServiceImpl fetchService;



    @Test
    void fetchProblemMediaWithSeleniumTest() throws Exception {

        String url = "https://www.inform.kz";
        FetchRequestDTO seleniumReq = new FetchRequestDTO("",url, true, true);

        var result = fetchService.fetch(seleniumReq);
        log.info("Selenium result: {}", result);

        assertNotNull(result, "Result dto should not be null");
        assertEquals(url, result.getUrl(), "Url should be equal");

        String payload = result.getBody();
        log.info("Selenium payload: {}", payload);


    }

}