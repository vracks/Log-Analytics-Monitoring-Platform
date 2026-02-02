package com.lamp.auth.entity;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class UserStatusConverter implements AttributeConverter<User.UserStatus, String> {

    @Override
    public String convertToDatabaseColumn(User.UserStatus status) {
        if (status == null) {
            return null;
        }
        return status.getValue();
    }

    @Override
    public User.UserStatus convertToEntityAttribute(String value) {
        if (value == null) {
            return null;
        }
        for (User.UserStatus status : User.UserStatus.values()) {
            if (status.getValue().equals(value)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unknown status: " + value);
    }
}
