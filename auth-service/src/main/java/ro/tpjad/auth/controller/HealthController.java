package ro.tpjad.auth.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

// The only endpoint the skeleton answers, so the route through the gateway can
// be tested before there is a login.
//
// TODO team member 2: delete this class and write the real controller:
//   POST /api/auth/login   username and password in, a token and the role out
//   POST /api/auth/logout  invalidates the token
//   GET  /api/auth/me      who the current token belongs to
//   POST /api/auth/users   creates an account, teacher only
@RestController
@RequestMapping("/api/auth")
@Tag(name = "Auth", description = "Accounts and the login token")
public class HealthController {

    @GetMapping("/ping")
    @Operation(summary = "Check that the service answers through the gateway")
    public Map<String, String> ping() {
        return Map.of(
                "service", "auth-service",
                "status", "skeleton",
                "owner", "team member 2");
    }
}
