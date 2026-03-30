package com.balto.tusk_backend.service;

import com.balto.tusk_backend.model.UserModel;
import com.balto.tusk_backend.model.UserPrincipal;
import com.balto.tusk_backend.repo.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

@Component
public class TuskUserDetailsService implements UserDetailsService {

    private final UserRepository repo;

    public TuskUserDetailsService(UserRepository repo) {
        this.repo = repo;
    }

    @Override
    public UserDetails loadUserByUsername(String usernameOrMail) throws UsernameNotFoundException {
        UserModel user = repo.findByUsernameOrEmail(usernameOrMail, usernameOrMail)
                .orElseThrow(() -> new UsernameNotFoundException(usernameOrMail));

        return new UserPrincipal(user);
    }
}
