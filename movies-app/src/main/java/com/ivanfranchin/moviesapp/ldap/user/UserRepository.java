package com.ivanfranchin.moviesapp.ldap.user;

import java.util.Optional;
import org.springframework.data.ldap.repository.LdapRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends LdapRepository<User> {

  Optional<User> findByUsername(String username);
}
