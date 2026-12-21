package com.nabdia.users.repository;

import com.nabdia.users.entity.*;
import java.util.*;
import org.springframework.data.jpa.repository.*;

public interface UtilisateurRepository extends JpaRepository<Utilisateur, UUID> {
    Optional<Utilisateur> findByEmail(String email);
}
