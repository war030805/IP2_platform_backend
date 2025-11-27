package be.kdg.platformbackend;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@SpringBootTest
@Import(TestContainersConfig.class)
@Disabled
class PlatformBackendApplicationTests {

	@Test
	void contextLoads() {
	}

}
