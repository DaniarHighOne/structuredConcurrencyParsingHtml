package kz.fcb.echo.core.htmlpagesfetchingunit.service;

import kz.fcb.echo.core.htmlpagesfetchingunit.domain.FetchRequestDTO;
import kz.fcb.echo.core.htmlpagesfetchingunit.domain.FetchResultDTO;

public interface FetchService {

    FetchResultDTO fetch(FetchRequestDTO request);

    boolean supportsRendering();

    boolean supportsProxy();
}
