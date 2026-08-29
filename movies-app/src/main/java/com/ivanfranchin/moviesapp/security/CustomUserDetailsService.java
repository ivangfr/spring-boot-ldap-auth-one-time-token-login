package com.ivanfranchin.moviesapp.security;

import com.ivanfranchin.moviesapp.ldap.group.Group;
import com.ivanfranchin.moviesapp.ldap.group.GroupRepository;
import com.ivanfranchin.moviesapp.ldap.user.User;
import com.ivanfranchin.moviesapp.ldap.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@RequiredArgsConstructor
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;
    private final GroupRepository groupRepository;

    @Override
    public CustomUserDetails loadUserByUsername(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User with username %s not found".formatted(username)));

        Group group = groupRepository.findByGidNumber(user.getGidNumber())
                .orElseThrow(() -> new UsernameNotFoundException(
                        "Group with gidNumber %s not found for user %s".formatted(user.getGidNumber(), username)));

        List<SimpleGrantedAuthority> authorities = Collections.singletonList(
                new SimpleGrantedAuthority(group.getName().toUpperCase()));

        return mapUserToCustomUserDetails(user, authorities);
    }

    private CustomUserDetails mapUserToCustomUserDetails(User user, List<SimpleGrantedAuthority> authorities) {
        CustomUserDetails customUserDetails = new CustomUserDetails();
        customUserDetails.setUsername(user.getUsername());
        customUserDetails.setPassword(fromAsciiArraytoString(user.getPassword(), user.getUsername()));
        customUserDetails.setName(user.getUsername());
        customUserDetails.setAuthorities(authorities);
        return customUserDetails;
    }

    private String fromAsciiArraytoString(String asciiArray, String username) {
        if (asciiArray == null || asciiArray.isBlank()) {
            return "";
        }
        String[] asciiValues = asciiArray.split(",");
        StringBuilder sb = new StringBuilder();
        for (String value : asciiValues) {
            String trimmed = value.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            try {
                sb.append((char) Integer.parseInt(trimmed));
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException(
                        "Invalid ASCII password encoding for user %s".formatted(username), e);
            }
        }
        return sb.toString();
    }
}