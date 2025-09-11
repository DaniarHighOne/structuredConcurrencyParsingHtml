package kz.fcb.echo.core.htmlpagesfetchingunit.domain;



public record FetchRequestDTO(String url, boolean proxy, boolean render) {
}
