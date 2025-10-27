package kz.fcb.echo.core.htmlpagesfetchingunit.service.impl;


import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import kz.fcb.echo.core.htmlpagesfetchingunit.service.ProxyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.classic.methods.HttpUriRequest;
import org.apache.hc.client5.http.config.RequestConfig;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;
import org.apache.hc.client5.http.impl.classic.HttpClientBuilder;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Proxy;
import java.net.URI;
import java.util.concurrent.TimeUnit;


@Service
@Profile({"bot-farm-proxy","default"})
@Order(1)
@Slf4j
@RequiredArgsConstructor
public class BotFarmProxyService implements ProxyService {

    private final ObjectMapper mapper;

    @Value("${bot-farm.url}")
    private String botFarmUrl;

    private static final String PROXY_PATH = "/proxy/";

    private static final RequestConfig CONFIG = RequestConfig.custom()
            .setConnectionRequestTimeout(50000, TimeUnit.MILLISECONDS)
            .setResponseTimeout(50000, TimeUnit.MILLISECONDS)
            .build();



    @Override
    public ProxyHolder getProxy() {
        try (CloseableHttpClient client = this.getHttpClient()) {
            String uri = this.botFarmUrl + PROXY_PATH;
            HttpUriRequest request = new HttpGet(URI.create(uri));
            request.setHeader("Accept", "application/json");
            try (CloseableHttpResponse response = client.execute(request)) {
                if (response.getCode() == 200) {
                    return extractResponse(response.getEntity().getContent().readAllBytes());
                }
                else {
                    throw new RuntimeException("Failed to get proxy from Bot Farm: " + response.getCode());
                }
            }
        } catch (Exception ex) {
            log.error("Error while getting proxy from Bot Farm", ex);
            throw new RuntimeException(ex);
        }
    }

    private ProxyHolder extractResponse(byte[] bytes) throws IOException {
        JsonNode dataNode = this.mapper.readTree(bytes).get("data");
        String ip = dataNode.path("ip_address").textValue();
        int port = dataNode.path("port").intValue();
        String username = dataNode.path("username").textValue();
        String password = dataNode.path("password").textValue();
        InetSocketAddress address = new InetSocketAddress(ip, port);
        Proxy proxy = new Proxy(Proxy.Type.HTTP, address);
        return new ProxyHolder(proxy, username, password);
    }

    private CloseableHttpClient getHttpClient() {
        return HttpClientBuilder
                .create()
                .setDefaultRequestConfig(CONFIG)
                .build();
    }
}
