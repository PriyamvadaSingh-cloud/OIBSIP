
package com.library.digital.repository;

import com.library.digital.entity.LibraryUser;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface LibraryUserRepository extends JpaRepository<LibraryUser, Long> {

    Optional<LibraryUser> findByEmail(String email);

    boolean existsByEmail(String email);
}

