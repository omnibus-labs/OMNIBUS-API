package umonaz.omnibus.launcher;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
@SpringBootApplication( 
	scanBasePackages = { "umonaz.omnibus.api", "umonaz.omnibus.service", "umonaz.omnibus.account", "umonaz.omnibus.client" } 
)
public class AccountApplication {
	public static void main(String[] args) {
		SpringApplication.run(AccountApplication.class, args);
	}
}
