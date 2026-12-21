package com.nabdia.users.repository;

import com.nabdia.users.entity.*;
import java.util.*;
import org.springframework.data.jpa.repository.*;

public interface ReponseRepository extends JpaRepository<Reponse, Long> {
    List<Reponse> findBySessionIdOrderById(UUID id);
    Optional<Reponse> findBySessionIdAndOperationId(UUID id, String operationId);
}
