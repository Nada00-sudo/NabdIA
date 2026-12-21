package com.nabdia.users.repository;

import com.nabdia.users.entity.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.domain.Pageable;
import jakarta.persistence.LockModeType;
import java.util.*;

public interface ReponseRepository extends JpaRepository<Reponse, Long> {
    List<Reponse> findBySessionIdOrderById(UUID id);
    Optional<Reponse> findBySessionIdAndOperationId(UUID id, String operationId);
}
