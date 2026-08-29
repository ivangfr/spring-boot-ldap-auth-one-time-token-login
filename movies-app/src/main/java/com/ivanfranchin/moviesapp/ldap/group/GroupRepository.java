package com.ivanfranchin.moviesapp.ldap.group;

import java.util.Optional;
import org.springframework.data.ldap.repository.LdapRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface GroupRepository extends LdapRepository<Group> {

  Optional<Group> findByGidNumber(String gidNumber);
}
