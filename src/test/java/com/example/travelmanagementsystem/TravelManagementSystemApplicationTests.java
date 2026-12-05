package com.example.travelmanagementsystem;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
        "jwt.secret=ThisIsAValidTestSecretKeyForJwtTesting123456789"
})
class TravelManagementSystemApplicationTests {

    @Test
    void contextLoads() {
    }

}