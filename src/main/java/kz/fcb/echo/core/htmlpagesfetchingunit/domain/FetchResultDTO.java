package kz.fcb.echo.core.htmlpagesfetchingunit.domain;


import kz.fcb.echo.core.htmlpagesfetchingunit.service.ProxyService;
import lombok.Builder;

import java.time.ZonedDateTime;

public class FetchResultDTO {

    private String id;
    private ZonedDateTime started;
    private ZonedDateTime completed;


    private ProxyService.ProxyHolder proxy;

    private String userAgent;



    private String status;
    private int statusCode;
    private String url;
    private String contentType;//TODO consider to be enum type
    private String body;

    private Exception exception;




    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    //TODO also need to think how to treat files like docx, pdf, images etc.

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public ProxyService.ProxyHolder getProxy() {
        return proxy;
    }

    public void setProxy(ProxyService.ProxyHolder proxy) {
        this.proxy = proxy;
    }

    public Exception getException() {
        return exception;
    }

    public void setException(Exception exception) {
        this.exception = exception;
    }

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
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
                "id='" + id + '\'' +
                "status=" + status +
                ", started=" + started +
                ", completed=" + completed +
                ", userAgent='" + userAgent + '\'' +
                ", statusCode=" + statusCode +
                ", url='" + url + '\'' +
                ", contentType='" + contentType + '\'' +
                ", body='" + body + '\'' +
                ", exception=" + exception +
                '}';
    }



}
