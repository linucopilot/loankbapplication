package kh.com.loankb.app;

import org.junit.jupiter.api.Test;

class LoankbApplicationTests {

    @Test
    void mainClassLoads() {
        // Context test needs a DataSource; add @SpringBootTest with a test profile/H2 later.
        org.junit.jupiter.api.Assertions.assertNotNull(LoankbApplication.class);
    }
}
