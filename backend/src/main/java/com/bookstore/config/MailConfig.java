package com.bookstore.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnProperty(name = "spring.mail.host", matchIfMissing = false)
public class MailConfig {
    // Mail configuration will only be active if spring.mail.host is set
}
