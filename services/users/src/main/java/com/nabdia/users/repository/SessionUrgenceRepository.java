package com.nabdia.users.repository;

import com.nabdia.users.entity.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.domain.Pageable;
import jakarta.persistence.LockModeType;
import java.util.*;

public interface SessionUrgenceRepository extends JpaRepository<SessionUrgence, UUID> {
    List<SessionUrgence> findByOwnerIdOrderByStartedAtDesc(UUID owner, Pageable page);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<SessionUrgence> findLockedById(UUID id);
}
