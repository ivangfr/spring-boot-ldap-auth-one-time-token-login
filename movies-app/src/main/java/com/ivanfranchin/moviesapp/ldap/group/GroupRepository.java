package com.ivanfranchin.moviesapp.ldap.group;

import org.springframework.data.ldap.repository.LdapRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface GroupRepository extends LdapRepository<Group> {

    Optional<Group> findByGidNumber(String gidNumber);
}