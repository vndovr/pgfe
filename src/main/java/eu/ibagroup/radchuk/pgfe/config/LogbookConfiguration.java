package eu.ibagroup.radchuk.pgfe.config;

import org.apache.commons.lang3.StringUtils;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.zalando.logbook.Logbook;

@Configuration
public class LogbookConfiguration {

    /**
     * Nice logger to log all incoming or outgoing http(s) calls
     *
     * @return
     */
    @Bean
    public Logbook logbook() {
        return Logbook.builder()
                .condition((request) -> {
                    String requestContentType = StringUtils.defaultString(request.getContentType());
                    return !"application/octet-stream".equals(requestContentType);
                })
                .build();
    }
}
