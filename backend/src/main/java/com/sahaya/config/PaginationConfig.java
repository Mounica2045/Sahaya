package com.sahaya.config;

import com.sahaya.util.ApiLimits;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.web.config.PageableHandlerMethodArgumentResolverCustomizer;

@Configuration
public class PaginationConfig {
    @Bean
    PageableHandlerMethodArgumentResolverCustomizer pageSizeLimit() {
        return resolver -> resolver.setMaxPageSize(ApiLimits.MAX_PAGE_SIZE);
    }
}
