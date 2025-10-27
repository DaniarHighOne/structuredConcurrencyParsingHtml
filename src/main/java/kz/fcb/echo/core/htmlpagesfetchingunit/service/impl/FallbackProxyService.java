package kz.fcb.echo.core.htmlpagesfetchingunit.service.impl;

import kz.fcb.echo.core.htmlpagesfetchingunit.service.ProxyService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Primary
@Slf4j
public class FallbackProxyService  implements ProxyService {

    private final List<ProxyService> proxyServices;

    public FallbackProxyService(List<ProxyService> proxyServices){
        this.proxyServices = proxyServices;
        log.info("Initialized fallback proxy with {} proxy services: {}",
                proxyServices.size(),
                proxyServices.stream()
                        .map(s -> s.getClass().getSimpleName())
                        .toList());
    }

    @Override
    public ProxyHolder getProxy() {

        Exception lastException = null;

        for(ProxyService proxyService : proxyServices){
            try {
                log.debug("Attempting to get proxy from: {}", proxyService.getClass().getSimpleName());
                ProxyHolder proxyHolder = proxyService.getProxy();

                if (proxyHolder != null){
                    log.info("Proxy from {} is used", proxyService.getClass().getSimpleName());
                    return proxyHolder;
                }
            } catch (Exception ex) {
                log.warn("Failed to get proxy from {}: {}", proxyService.getClass().getSimpleName(),
                        ex.getMessage());
                lastException = ex;
            }
        }

        log.error("All proxy services failed to get proxy");
        throw new RuntimeException("Failed to get proxy", lastException);
    }
}
