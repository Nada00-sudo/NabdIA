package com.nabdia.users.repository;

import com.nabdia.users.entity.*;
import jakarta.persistence.LockModeType;
import java.util.*;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;

public interface SessionUrgenceRepository extends JpaRepository<SessionUrgence, UUID> {
    List<SessionUrgence> findByOwnerIdOrderByStartedAtDesc(UUID owner, Pageable page);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<SessionUrgence> findLockedById(UUID id);
}
