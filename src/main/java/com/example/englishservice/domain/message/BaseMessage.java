package com.example.englishservice.domain.message;

import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
@Data
@Builder
public class BaseMessage implements Serializable {
    private String status;
    private boolean success;
    private String message;

    public BaseMessage() {}

    public BaseMessage(String status, boolean success, String message) {
        this.status = status;
        this.message = message;
        this.success = success;
    }

    public BaseMessage(String status, String message) {
        this.status = status;
        this.message = message;
    }

    public boolean isSuccess() {
        return success;
    }

}
