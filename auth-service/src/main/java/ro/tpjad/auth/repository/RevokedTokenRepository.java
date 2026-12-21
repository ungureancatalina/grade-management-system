package ro.tpjad.auth.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import ro.tpjad.auth.entity.RevokedToken;

import java.time.Instant;
import java.util.UUID;

public interface RevokedTokenRepository extends JpaRepository<RevokedToken, UUID> {

    // Expired tokens already fail validation, so their ids can be removed in one query
    @Modifying
    @Query("delete from RevokedToken t where t.expiresAt <= :now")
    void deleteExpired(Instant now);
}
