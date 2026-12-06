package com.community.reporting;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class HomeControllerTest
{
    @Test
    void testHome()
    {
        HomeController controller = new HomeController();

        assertEquals("index", controller.home());
    }
}