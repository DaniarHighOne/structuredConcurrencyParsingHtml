package kz.fcb.echo.core.htmlpagesfetchingunit;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class HtmlPagesFetcherUnitApplication {

	public static void main(String[] args) {
		SpringApplication.run(HtmlPagesFetcherUnitApplication.class, args);

        //System.setProperty("webdriver.gecko.driver", "/usr/local/bin/geckodriver");
	}

}
