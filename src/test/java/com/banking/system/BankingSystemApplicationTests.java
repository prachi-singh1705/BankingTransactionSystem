
package com.banking.system;

import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.test.context.SpringBootTest;
import org.mockito.MockedStatic;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.Mockito.mockStatic;

@SpringBootTest
class BankingSystemApplicationTests {

    @Test
    void contextLoads() {
    }

    @Test
    void mainShouldInvokeSpringApplicationRun() {

        String[] args = {"--spring.main.web-application-type=none"};

        try (MockedStatic<SpringApplication> mockedSpring =
                     mockStatic(SpringApplication.class)) {

            assertDoesNotThrow(() ->
                    BankingSystemApplication.main(args)
            );

            mockedSpring.verify(() ->
                    SpringApplication.run(
                            BankingSystemApplication.class,
                            args
                    )
            );
        }
    }
}
