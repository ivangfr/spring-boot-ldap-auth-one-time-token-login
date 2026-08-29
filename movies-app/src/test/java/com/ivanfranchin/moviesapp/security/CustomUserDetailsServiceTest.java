package com.ivanfranchin.moviesapp.security;

import com.ivanfranchin.moviesapp.ldap.group.Group;
import com.ivanfranchin.moviesapp.ldap.group.GroupRepository;
import com.ivanfranchin.moviesapp.ldap.user.User;
import com.ivanfranchin.moviesapp.ldap.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@SpringBootTest(classes = CustomUserDetailsService.class)
class CustomUserDetailsServiceTest {

    @MockitoBean
    private UserRepository userRepository;

    @MockitoBean
    private GroupRepository groupRepository;

    @Autowired
    private UserDetailsService userDetailsService;

    @Test
    void loadUserByUsernameReturnsDetailsWithDecodedPasswordAndUppercasedAuthority() {
        User user = new User();
        user.setUsername("alice");
        user.setGidNumber("1000");
        user.setPassword("104,105");

        Group group = new Group();
        group.setGidNumber("1000");
        group.setName("users");

        when(userRepository.findByUsername("alice")).thenReturn(Optional.of(user));
        when(groupRepository.findByGidNumber("1000")).thenReturn(Optional.of(group));

        CustomUserDetails details = (CustomUserDetails) userDetailsService.loadUserByUsername("alice");

        assertThat(details.getUsername()).isEqualTo("alice");
        assertThat(details.getPassword()).isEqualTo("hi");
        assertThat(details.getAuthorities())
                .extracting("authority")
                .containsExactly("USERS");
    }

    @Test
    void loadUserByUsernameThrowsWhenUserNotFound() {
        when(userRepository.findByUsername("missing")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userDetailsService.loadUserByUsername("missing"))
                .isInstanceOf(UsernameNotFoundException.class);
    }

    @Test
    void loadUserByUsernameThrowsWhenGroupNotFound() {
        User user = new User();
        user.setUsername("alice");
        user.setGidNumber("1000");

        when(userRepository.findByUsername("alice")).thenReturn(Optional.of(user));
        when(groupRepository.findByGidNumber("1000")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userDetailsService.loadUserByUsername("alice"))
                .isInstanceOf(UsernameNotFoundException.class);
    }

    @Test
    void loadUserByUsernameDecodesBlankPasswordToEmptyString() {
        User user = new User();
        user.setUsername("alice");
        user.setGidNumber("1000");
        user.setPassword("");

        Group group = new Group();
        group.setGidNumber("1000");
        group.setName("users");

        when(userRepository.findByUsername("alice")).thenReturn(Optional.of(user));
        when(groupRepository.findByGidNumber("1000")).thenReturn(Optional.of(group));

        CustomUserDetails details = (CustomUserDetails) userDetailsService.loadUserByUsername("alice");

        assertThat(details.getPassword()).isEmpty();
    }

    @Test
    void loadUserByUsernameThrowsOnInvalidAsciiPassword() {
        User user = new User();
        user.setUsername("alice");
        user.setGidNumber("1000");
        user.setPassword("104,zzz");

        Group group = new Group();
        group.setGidNumber("1000");
        group.setName("users");

        when(userRepository.findByUsername("alice")).thenReturn(Optional.of(user));
        when(groupRepository.findByGidNumber("1000")).thenReturn(Optional.of(group));

        assertThatThrownBy(() -> userDetailsService.loadUserByUsername("alice"))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
