package com.community.reporting;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:sqlite::memory:",
    "app.admin.password=TestPassword123"
})
class ReportingApplicationTests
{
    @Test
    void contextLoads()
    {
    }
}
