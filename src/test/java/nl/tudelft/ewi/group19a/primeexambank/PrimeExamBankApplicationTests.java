package nl.tudelft.ewi.group19a.primeexambank;

import static org.assertj.core.api.Assertions.assertThat;

import nl.tudelft.ewi.group19a.primeexambank.controllers.HomeController;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;


@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class PrimeExamBankApplicationTests {

    @Autowired
    private HomeController controller;

    @Test
    void contextLoads() throws Exception {
        assertThat(controller).isNotNull();
    }
}
