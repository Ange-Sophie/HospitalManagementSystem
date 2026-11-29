package com.hospital.security;

import com.hospital.model.*;
import com.hospital.repository.UserRepository;
import org.springframework.security.oauth2.client.userinfo.*;
import org.springframework.security.oauth2.core.*;
import org.springframework.security.oauth2.core.user.*;
import org.springframework.stereotype.Service;
import java.util.Set;

@Service
public class GoogleOAuth2UserService extends DefaultOAuth2UserService {
    private final UserRepository users;
    public GoogleOAuth2UserService(UserRepository users) { this.users = users; }

    @Override
    public OAuth2User loadUser(OAuth2UserRequest request) throws OAuth2AuthenticationException {
        OAuth2User google = super.loadUser(request);
        String email = google.getAttribute("email");
        String subject = google.getAttribute("sub");
        String name = google.getAttribute("name");
        Boolean verified = google.getAttribute("email_verified");
        if (email == null || subject == null || !Boolean.TRUE.equals(verified)) {
            throw new OAuth2AuthenticationException(new OAuth2Error("invalid_user_info"),
                    "Google account must have a verified email.");
        }
        AppUser user = users.findByGoogleSubject(subject).orElseGet(() -> {
            AppUser existing = users.findByEmail(email).orElse(null);
            if (existing != null) {
                // Do not silently link an existing local account to a Google identity.
                throw new OAuth2AuthenticationException(new OAuth2Error("account_link_required"),
                        "An account with this email already exists. Sign in locally before linking Google.");
            }
            AppUser created = new AppUser();
            created.setEmail(email);
            created.setFullName(name == null ? email : name);
            created.setPassword("{noop}OAUTH2_ACCOUNT_NO_LOCAL_PASSWORD");
            created.setRoles(Set.of(Role.PATIENT));
            created.setGoogleSubject(subject);
            return users.save(created);
        });
        return google;
    }
}
