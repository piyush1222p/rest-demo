package com.engineering.digest.rest_demo.security;

import com.engineering.digest.rest_demo.model.User;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class AccessControl {
    public User getloggedInUser(){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        assert authentication != null;
        return (User) authentication.getPrincipal();
    }

    public boolean isAdmin(@NonNull User user){
        return user.getRole().equals("ADMIN");
    }

    public void allowOnlyAdmin(){
        User loggedInUser = getloggedInUser();
        if(!isAdmin(loggedInUser)){
            log.warn("User {} attempted admin-only action",loggedInUser.getUsername());
            throw new AccessDeniedException("You are not authorized to perform this action.");
        }
    }

    public void allowSameUserOrAdmin(int userId){
        User loggedInUser = getloggedInUser();
        if(loggedInUser.getId() != userId && !isAdmin(loggedInUser)){
            log.warn("User {} tried to access data of user {}",loggedInUser.getUsername(),userId);
            throw new AccessDeniedException("You can only access your own data");
        }
    }
}
