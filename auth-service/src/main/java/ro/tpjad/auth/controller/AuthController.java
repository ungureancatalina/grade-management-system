package ro.tpjad.auth.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import ro.tpjad.auth.dto.LoginRequest;
import ro.tpjad.auth.dto.UserRequest;
import ro.tpjad.auth.dto.UserResponse;
import ro.tpjad.auth.service.AuthService;

// REST endpoints for account creation and the current login
@RestController
@RequestMapping("/api/auth")
@Tag(name = "Auth", description = "Accounts and the login token")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    @Operation(summary = "Log in",
            description = "Exchange a username and password for a signed JWT and the account details.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Logged in"),
            @ApiResponse(responseCode = "400", description = "Missing or malformed credentials"),
            @ApiResponse(responseCode = "401", description = "Invalid credentials or disabled account")
    })
    public ResponseEntity<UserResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(authService.login(request));
    }

    @PostMapping("/logout")
    @Operation(summary = "Log out", description = "Revoke the current JWT until its expiry.")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Token revoked"),
            @ApiResponse(responseCode = "401", description = "Missing, invalid, expired or revoked token")
    })
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@Parameter(hidden = true)
                       @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization) {
        authService.logout(authorization);
    }

    @GetMapping("/me")
    @Operation(summary = "Get the current account",
            description = "Check the JWT, revocation status and account before returning the current user.")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Active session"),
            @ApiResponse(responseCode = "401", description = "Missing, invalid, expired or revoked token")
    })
    public ResponseEntity<UserResponse> me(@Parameter(hidden = true)
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(authService.me(authorization));
    }

    @PostMapping("/users")
    @Operation(summary = "Create an account",
            description = "Teachers can create accounts. Only students need a studentId from grades-service.")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Account created"),
            @ApiResponse(responseCode = "400", description = "Invalid account details"),
            @ApiResponse(responseCode = "401", description = "Missing, invalid, expired or revoked token"),
            @ApiResponse(responseCode = "403", description = "Only teachers can create accounts"),
            @ApiResponse(responseCode = "404", description = "Unknown student id"),
            @ApiResponse(responseCode = "409", description = "Username already in use"),
            @ApiResponse(responseCode = "503", description = "Student id could not be checked")
    })
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse create(@Parameter(hidden = true)
                               @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization,
                               @Valid @RequestBody UserRequest request) {
        return authService.create(authorization, request);
    }
}
