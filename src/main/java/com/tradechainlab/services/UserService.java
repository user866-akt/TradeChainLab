package com.tradechainlab.services;

import com.tradechainlab.dto.UpdateProfileDto;
import com.tradechainlab.dto.UserRegistrationDto;
import com.tradechainlab.models.User;

public interface UserService {

    User register(UserRegistrationDto dto);

    boolean confirmEmail(String token);

    void updateProfile(Long userId, UpdateProfileDto dto);

    void resendConfirmationEmail(Long userId);

    User findById(Long id);
}