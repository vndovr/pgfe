package eu.ibagroup.radchuk.pgfe.service;

import io.pgfe.PgfeListener;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class PgNotificationHandler {

    @PgfeListener(channel = "topic1")
    public void handle1(String message) {
        log.info("Got message: {}", message);
    }

    @PgfeListener(channel = "topic2")
    public void handle2(String message) {
        log.info("Got message: {}", message);
    }


    @PgfeListener(channel = "topic1")
    public void handle11(String message) {
        log.info("Got 1 message: {}", message);
    }

}
