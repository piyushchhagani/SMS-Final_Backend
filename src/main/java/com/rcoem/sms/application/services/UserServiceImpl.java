package com.rcoem.sms.application.services;

import com.rcoem.sms.application.dto.JwtResponse;
import com.rcoem.sms.application.dto.StudentDetails;
import com.rcoem.sms.application.dto.UserDetails;
import com.rcoem.sms.application.mapper.UserMapper;
import com.rcoem.sms.application.utils.JwtUtil;
import com.rcoem.sms.application.utils.PasswordUtil;
import com.rcoem.sms.domain.entities.AuthCredentials;
import com.rcoem.sms.domain.entities.UserInfo;
import com.rcoem.sms.domain.repositories.AuthCredentialsRepository;
import com.rcoem.sms.domain.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;
import java.util.regex.Pattern;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private StudentService studentService;

    @Autowired
    private AuthCredentialsRepository authCredentialsRepository;

    @Autowired
    private JwtUtil jwtUtil;

    private static final String EMAIL_PATTERN = "^[A-Za-z0-9+_.-]+@(.+)$";
    private static final String MOBILE_PATTERN = "^[0-9]{10}$";

    private boolean isValidEmail(String email) {
        return email != null && Pattern.matches(EMAIL_PATTERN, email);
    }

    private boolean isValidMobile(String mobile) {
        return mobile != null && Pattern.matches(MOBILE_PATTERN, mobile);
    }

    @Override
    @Transactional
    public UserDetails registerUser(UserDetails userDetails) {

        if (!isValidEmail(userDetails.getEmail())) {
            throw new RuntimeException("Invalid email format");
        }

        if (userDetails.getMobileNumber() != null && !userDetails.getMobileNumber().isEmpty()) {
            if (!isValidMobile(userDetails.getMobileNumber())) {
                throw new RuntimeException("Invalid mobile format. Must be 10 digits");
            }
        }

        if (userRepository.findByEmail(userDetails.getEmail()).isPresent()) {
            throw new RuntimeException("Email already exists");
        }

        if (userDetails.getMobileNumber() != null && !userDetails.getMobileNumber().isEmpty()) {
            if (userRepository.findByMobileNumber(userDetails.getMobileNumber()).isPresent()) {
                throw new RuntimeException("Mobile number already exists");
            }
        }

        if (userDetails.getPassword() == null || userDetails.getPassword().length() < 6) {
            throw new RuntimeException("Password must be at least 6 characters");
        }

        String uid = "USER" + UUID.randomUUID();
        userDetails.setId(uid);

        UserInfo userInfo = userMapper.toEntity(userDetails);
        userInfo = userRepository.saveAndFlush(userInfo);

        String salt = PasswordUtil.generateSalt();
        String passwordHash = PasswordUtil.hashPassword(userDetails.getPassword(), salt);

        AuthCredentials authCredentials = new AuthCredentials();
        authCredentials.setUserId(userInfo.getId());
        authCredentials.setPasswordHash(passwordHash);
        authCredentials.setSalt(salt);
        authCredentialsRepository.save(authCredentials);

        UserDetails saved = userMapper.toDto(userInfo);

        if ("student".equalsIgnoreCase(userDetails.getType())) {
            studentService.createStudent(StudentDetails.builder()
                    .id(userDetails.getId())
                    .name(userDetails.getName())
                    .email(userDetails.getEmail())
                    .mobileNumber(userDetails.getMobileNumber())
                    .gender(userDetails.getGender())
                    .dateOfBirth(userDetails.getDateOfBirth())
                    .points(0)
                    .build());
        }

        return saved;
    }

    @Override
    public JwtResponse signInUser(String email, String password) {
        if (!isValidEmail(email)) {
            throw new RuntimeException("Invalid email format");
        }

        UserInfo userInfo = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        AuthCredentials credentials = authCredentialsRepository.findByUserId(userInfo.getId())
                .orElseThrow(() -> new RuntimeException("Authentication credentials not found"));

        if (!PasswordUtil.verifyPassword(password, credentials.getSalt(), credentials.getPasswordHash())) {
            throw new RuntimeException("Invalid credentials");
        }

        UserDetails userDetails = userMapper.toDto(userInfo);
        String token = jwtUtil.generateToken(userInfo.getId(), userInfo.getEmail(), userInfo.getType());

        return JwtResponse.builder()
                .token(token)
                .user(userDetails)
                .build();
    }

    @Override
    public UserDetails getUserDetails(String userId) {
        UserInfo userInfo = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return userMapper.toDto(userInfo);
    }

    @Override
    @Transactional
    public UserDetails updateUserDetails(String userId, UserDetails userDetails) {
        UserInfo userInfo = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (userDetails.getEmail() != null && !userDetails.getEmail().equals(userInfo.getEmail())) {
            if (!isValidEmail(userDetails.getEmail())) {
                throw new RuntimeException("Invalid email format");
            }
            if (userRepository.findByEmail(userDetails.getEmail()).isPresent()) {
                throw new RuntimeException("Email already exists");
            }
            userInfo.setEmail(userDetails.getEmail());
        }

        if (userDetails.getMobileNumber() != null &&
                !userDetails.getMobileNumber().equals(userInfo.getMobileNumber())) {

            if (!isValidMobile(userDetails.getMobileNumber())) {
                throw new RuntimeException("Invalid mobile number format. Must be 10 digits");
            }
            if (userRepository.findByMobileNumber(userDetails.getMobileNumber()).isPresent()) {
                throw new RuntimeException("Mobile number already exists");
            }
            userInfo.setMobileNumber(userDetails.getMobileNumber());
        }

        if (userDetails.getName() != null) {
            userInfo.setName(userDetails.getName());
        }
        if (userDetails.getGender() != null) {
            userInfo.setGender(userDetails.getGender());
        }
        if (userDetails.getDateOfBirth() != null) {
            userInfo.setDateOfBirth(userDetails.getDateOfBirth());
        }

        userInfo = userRepository.save(userInfo);
        return userMapper.toDto(userInfo);
    }

    @Override
    public UserDetails getUserDetails(UserDetails userDetails) {
        return getUserDetails(userDetails.getId());
    }

    @Override
    public void updateUserType(UserDetails userDetails) {
        // implement if needed
    }
}