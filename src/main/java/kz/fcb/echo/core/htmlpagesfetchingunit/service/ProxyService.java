package kz.fcb.echo.core.htmlpagesfetchingunit.service;

import java.net.Proxy;
import java.util.Base64;

public interface ProxyService {

    ProxyHolder getProxy();

    record ProxyHolder(Proxy proxy, String username, String password){

        public String basicAuthToken(){
            String basicAuthUnencoded = "%s:%s".formatted(username, password);
            return Base64.getEncoder().encodeToString(basicAuthUnencoded.getBytes());
        }
    }


}
