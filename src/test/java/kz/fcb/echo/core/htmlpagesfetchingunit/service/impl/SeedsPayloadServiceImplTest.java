package kz.fcb.echo.core.htmlpagesfetchingunit.service.impl;

import kz.alem.semantics.sql.orm.model.Url;
import kz.alem.semantics.links.rest.client.dao.impl.UrlDaoClient;
import kz.fcb.echo.core.htmlpagesfetchingunit.service.SeedsPayloadService;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;


@SpringBootTest
@Slf4j
class SeedsPayloadServiceImplTest {

    @Autowired
    private SeedsPayloadService seedsPayloadService;

    @Value("${links.rest.url}")
    private String restApiUrl;

    @Test
    void getSeedsUrlPayloadReturnTest() {
        log.info("Test connection and return payload from rest api: {}", restApiUrl);

        try {
            List<Url> urls = seedsPayloadService.getSeedsUrlPayload();
            //assertNotNull(urls, "URLs set should not be null");
            log.info("Urls: {}", urls);


        } catch(RestClientException ex) {
        log.error("Error while fetching seeds payload from rest api: {}", restApiUrl, ex);
            fail("Error while fetching seeds payload from rest api: " + ex.getMessage());
        }
    }

    @Test
    void testDirectRestConnection() {
        log.info("test direct connection to pg rest api: {}", restApiUrl);

        try {
            RestClient restClient = RestClient.builder()
                    .baseUrl(restApiUrl)
                    .build();

            String response = restClient.get()
                    .uri("/page/getPagesByStatus")
                    .retrieve()
                    .body(String.class);

            //assertNotNull(response, "Response should not be null");
            log.info("Response: {}", response);

        } catch(RestClientException ex) {
            log.error("Error while fetching seeds payload from rest api: {}", restApiUrl, ex);
            fail("Error while fetching seeds payload from rest api: " + ex.getMessage());
        }
    }
}