package com.community.reporting;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class HomeControllerTest {

    @Test
    void testHome() {
        HomeController controller = new HomeController();

        String actual = controller.home();

        assertEquals("Welcome to the Community Reporting App!", actual);
    }
}