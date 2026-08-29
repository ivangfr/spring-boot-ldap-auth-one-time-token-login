package com.ivanfranchin.moviesapp.ldap.group;

import javax.naming.Name;
import lombok.Data;
import org.springframework.ldap.odm.annotations.Attribute;
import org.springframework.ldap.odm.annotations.Entry;
import org.springframework.ldap.odm.annotations.Id;

@Data
@Entry(
    base = "ou=groups",
    objectClasses = {"posixGroup", "top"})
public class Group {

  @Id private Name id;

  @Attribute(name = "gidnumber")
  private String gidNumber;

  @Attribute(name = "cn")
  private String name;
}
