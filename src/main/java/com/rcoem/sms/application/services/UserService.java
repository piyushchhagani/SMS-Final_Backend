package com.rcoem.sms.application.services;

import com.rcoem.sms.application.dto.JwtResponse;
import com.rcoem.sms.application.dto.UserDetails;

public interface UserService {
    UserDetails registerUser(UserDetails userDetails);
    JwtResponse signInUser(String email, String password);
    UserDetails getUserDetails(String userId);
    UserDetails updateUserDetails(String userId, UserDetails userDetails);
    UserDetails getUserDetails(UserDetails userDetails);
    void updateUserType(UserDetails userDetails);
}
