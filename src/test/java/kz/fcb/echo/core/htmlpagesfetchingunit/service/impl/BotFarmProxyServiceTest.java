package kz.fcb.echo.core.htmlpagesfetchingunit.service.impl;

import kz.fcb.echo.core.htmlpagesfetchingunit.service.ProxyService;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Slf4j
@ActiveProfiles("bot-farm-proxy")
@EnabledIfSystemProperty(named="integration.test.enabled", matches="true")
class BotFarmProxyServiceTest {

    @Autowired
    ProxyService proxyService;

    @Test
    void testGetProxyFromBotFarm() {
        ProxyService.ProxyHolder proxyHolder = this.proxyService.getProxy();

        assertNotNull(proxyHolder);
        assertNotNull(proxyHolder.proxy());
//        assertNotNull(proxyHolder.username());
//        assertNotNull(proxyHolder.password());

        log.info("Retrieved proxy: {}", proxyHolder.proxy());
        log.info("Username: {}", proxyHolder.username());

    }
}