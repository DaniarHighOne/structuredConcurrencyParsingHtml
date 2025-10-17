package kz.fcb.echo.core.htmlpagesfetchingunit.service.impl;

import kz.alem.semantics.sql.orm.model.Url;
import kz.alem.semantics.links.rest.client.dao.impl.UrlDaoClient;
import kz.fcb.echo.core.htmlpagesfetchingunit.service.SeedsPayloadService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.retry.support.RetryTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

import java.util.List;
import java.util.Set;

@Service
@Slf4j
public class SeedsPayloadServiceImpl implements SeedsPayloadService {

    private final PgRestHttpClient pgRestHttpClient;
    private final RetryTemplate retryTemplate;

    public SeedsPayloadServiceImpl(RestClient.Builder builder,
                                   @Value("${links.rest.url}") String restApiUrl, RetryTemplate retryTemplate) {
        this.retryTemplate = retryTemplate;
        RestClient restClient = builder
                .baseUrl(restApiUrl)
                .build();
        RestClientAdapter restClientAdapter = RestClientAdapter.create(restClient);
        this.pgRestHttpClient = HttpServiceProxyFactory
                .builder()
                .exchangeAdapter(restClientAdapter)
                .build()
                .createClient(PgRestHttpClient.class);

    }

    @Override
    public List<Url> getSeedsUrlPayload() {

        return retryTemplate.execute(context -> {
            List<Url> foundSeeds = this.pgRestHttpClient.getSeedsUrlPayload("media", "ONLINE", 0, 100);
            log.info("Found seeds: {}", foundSeeds.size());
            return foundSeeds;
                }, context -> {
            log.error("Error while fetching seeds payload from rest api: {}, with retry {}", context.getLastThrowable().getMessage(), context.getRetryCount());
            throw new RuntimeException(context.getLastThrowable());
                });
    }
}

interface PgRestHttpClient {

    @GetExchange("/url")
    List<Url> getSeedsUrlPayload(@RequestParam(value="type") String type,
                                 @RequestParam(value="status") String status,
                                 @RequestParam(value="start") Integer start,
                                 @RequestParam(value="limit") Integer limit);

}
