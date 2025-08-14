package eu.ibagroup.radchuk.pgfe.config;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class MvcConfiguration implements WebMvcConfigurer {

    @Value("${rqueue.web.url.prefix:}")
    private String rqueueWebUrlPrefix;

    public void addResourceHandlers(org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry registry) {
        if (!StringUtils.isEmpty(rqueueWebUrlPrefix)) {
            registry
                    .addResourceHandler(rqueueWebUrlPrefix + "/**")
                    .addResourceLocations("classpath:/public/");
        } else if (!registry.hasMappingForPattern("/**")) {
            registry.addResourceHandler("/**").addResourceLocations("classpath:/public/");
        }

    }
}
