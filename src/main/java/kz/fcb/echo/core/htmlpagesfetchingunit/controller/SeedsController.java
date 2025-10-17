package kz.fcb.echo.core.htmlpagesfetchingunit.controller;


import io.swagger.v3.oas.annotations.tags.Tag;
import kz.alem.semantics.sql.orm.model.Url;
import kz.fcb.echo.core.htmlpagesfetchingunit.service.SeedsPayloadService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("api/v1/seeds")
@Tag(name= "Seeds management", description = "Seeds testing endpoint")
public class SeedsController {


    private final SeedsPayloadService seedsPayloadService;


    public SeedsController(SeedsPayloadService seedsPayloadService) {
        this.seedsPayloadService = seedsPayloadService;
    }

    @GetMapping("/upload")
    public List<Url> getSeedsPayload(){
        return seedsPayloadService.getSeedsUrlPayload();
    }

}
