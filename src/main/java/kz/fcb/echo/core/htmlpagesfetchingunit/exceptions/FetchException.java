package kz.fcb.echo.core.htmlpagesfetchingunit.exceptions;

public class FetchException extends RuntimeException {
    public FetchException(String message) { super(message); }
    public FetchException(String message, Throwable cause) { super(message, cause); }
}