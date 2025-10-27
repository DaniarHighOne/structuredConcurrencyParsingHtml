package kz.fcb.echo.core.htmlpagesfetchingunit.service.impl;


import kz.fcb.echo.core.htmlpagesfetchingunit.service.ProxyService;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Service;

import java.net.InetSocketAddress;
import java.net.Proxy;

@Service
@Profile({"static-proxy"})
@Order(2)
public class StaticProxyService implements ProxyService {

    private static final String IP_HOST = "89.40.222.146";
    private static final int PORT = 6522;
    private static final String USERNAME = "izqvgquj";
    private static final String PASSWORD = "ksep8yvg68b2";


    @Override
    public ProxyHolder getProxy() {
        InetSocketAddress address = new InetSocketAddress(IP_HOST, PORT);
        Proxy proxy = new Proxy(Proxy.Type.HTTP, address);
        return new ProxyHolder(proxy, USERNAME, PASSWORD);
    }
}
