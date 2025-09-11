package kz.fcb.echo.core.htmlpagesfetchingunit.domain;


import kz.fcb.echo.core.htmlpagesfetchingunit.service.ProxyService;

import java.time.ZonedDateTime;

public class FetchResultDTO {

    private FetchRequestDTO request;

    private ZonedDateTime started;
    private ZonedDateTime completed;


    private ProxyService.ProxyHolder proxy;

    private String userAgent;

    private int statusCode;
    private String effectiveUrl;
    private String contentType;//TODO consider to be enum type
    private String payload;

    private Exception exception;



    //TODO also need to think how to treat files like docx, pdf, images etc.


    public FetchRequestDTO getRequest() {
        return request;
    }

    public ProxyService.ProxyHolder getProxy() {
        return proxy;
    }

    public void setProxy(ProxyService.ProxyHolder proxy) {
        this.proxy = proxy;
    }


    public void setRequest(FetchRequestDTO request) {
        this.request = request;
    }

    public Exception getException() {
        return exception;
    }

    public void setException(Exception exception) {
        this.exception = exception;
    }

    public String getPayload() {
        return payload;
    }

    public void setPayload(String payload) {
        this.payload = payload;
    }

    public String getEffectiveUrl() {
        return effectiveUrl;
    }

    public void setEffectiveUrl(String effectiveUrl) {
        this.effectiveUrl = effectiveUrl;
    }

    public String getUserAgent() {
        return userAgent;
    }

    public void setUserAgent(String userAgent) {
        this.userAgent = userAgent;
    }

    public String getContentType() {
        return contentType;
    }

    public void setContentType(String contentType) {
        this.contentType = contentType;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public void setStatusCode(int statusCode) {
        this.statusCode = statusCode;
    }

    public ZonedDateTime getCompleted() {
        return completed;
    }

    public void setCompleted(ZonedDateTime completed) {
        this.completed = completed;
    }

    public ZonedDateTime getStarted() {
        return started;
    }

    public void setStarted(ZonedDateTime started) {
        this.started = started;
    }

    @Override
    public String toString() {
        return "FetchResultDTO{" +
                "request=" + request +
                ", started=" + started +
                ", completed=" + completed +
                ", userAgent='" + userAgent + '\'' +
                ", statusCode=" + statusCode +
                ", effectiveUrl='" + effectiveUrl + '\'' +
                ", contentType='" + contentType + '\'' +
                ", payload='" + payload + '\'' +
                ", exception=" + exception +
                '}';
    }



}
