package ro.tpjad.auth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// Entry point of auth-service, the module that will own the accounts and the
// login token. It listens on port 8083 and has a database of its own, so the
// marks and the passwords never live in the same schema.
@SpringBootApplication
public class AuthServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(AuthServiceApplication.class, args);
    }
}
