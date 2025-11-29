package com.rcoem.sms.domain.entities;

import jakarta.persistence.*;
import lombok.*;

@Data
@Entity(name = "auth_credentials")
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthCredentials {
    @Id
    @Column(name = "user_id")
    String userId;
    
    @Column(nullable = false)
    String passwordHash;
    
    @Column(nullable = false)
    String salt;
    
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", referencedColumnName = "id", insertable = false, updatable = false)
    UserInfo user;
}

