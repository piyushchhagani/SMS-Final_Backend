package com.rcoem.sms.application.mapper;

import com.rcoem.sms.application.dto.StudentDetails;
import com.rcoem.sms.application.dto.UserDetails;
import com.rcoem.sms.domain.entities.StudentInfo;
import com.rcoem.sms.domain.entities.UserInfo;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {
    public UserDetails toDto(UserInfo userInfo) {
        return UserDetails.builder()
                .id(userInfo.getId())
                .name(userInfo.getName())
                .email(userInfo.getEmail())
                .mobileNumber(userInfo.getMobileNumber())
                .gender(userInfo.getGender())
                .dateOfBirth(userInfo.getDateOfBirth())
                .type(userInfo.getType())
                .build();
    }
    public UserInfo toEntity(UserDetails userInfo) {
        return UserInfo.builder()
                .id(userInfo.getId())
                .name(userInfo.getName())
                .email(userInfo.getEmail())
                .mobileNumber(userInfo.getMobileNumber())
                .gender(userInfo.getGender())
                .dateOfBirth(userInfo.getDateOfBirth())
                .type(userInfo.getType())
                .build();
    }
}
