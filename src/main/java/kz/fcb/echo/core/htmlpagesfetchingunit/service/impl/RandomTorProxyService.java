package kz.fcb.echo.core.htmlpagesfetchingunit.service.impl;


import kz.fcb.echo.core.htmlpagesfetchingunit.service.ProxyService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Service;

import java.net.InetSocketAddress;
import java.net.Proxy;
import java.util.Random;
import java.util.stream.IntStream;

@Service
@Slf4j
@Profile({"tor-proxy"})
@Order(3)
public class RandomTorProxyService implements ProxyService {

    private final static int[] PORTS = IntStream.rangeClosed(9152,10152).toArray();
    private static final String IP = "192.168.30.211";

    @Override
    public ProxyHolder getProxy() {
        InetSocketAddress address = new InetSocketAddress(IP, getRandomPorts());
        Proxy proxy = new Proxy(Proxy.Type.HTTP, address);
        log.debug("Returning proxy: {}", proxy);

        return new ProxyHolder(proxy, null, null);
    }

    private int getRandomPorts() {
        return PORTS[new Random().nextInt(PORTS.length)];
    }
}
