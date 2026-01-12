package com.example.englishservice.controller;

import com.example.englishservice.domain.message.ResponseMessage;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static com.example.englishservice.common.Constants.API_RESPONSE.*;
import static com.example.englishservice.common.Constants.STATUS_COMMON.*;

public abstract class CommonController {

    protected <T> ResponseEntity<?> toSuccessResult(T data, String successMessage) {
        ResponseMessage<T> message = new ResponseMessage<>();

        message.setStatus(RETURN_CODE_SUCCESS);
        message.setSuccess(RESPONSE_STATUS_TRUE);
        message.setMessage(successMessage);
        message.setData(data );

        return new ResponseEntity<>(message, HttpStatus.OK);
    }

    protected <T> ResponseEntity<?> toExceptionResult(String errorMessage, String code) {
        ResponseMessage<T> message = new ResponseMessage<>();

        message.setSuccess(RESPONSE_STATUS_FALSE);
        message.setStatus(code);
        message.setMessage(errorMessage);

        return new ResponseEntity<>(message, HttpStatus.BAD_REQUEST);
    }

    protected <T> ResponseEntity<?> toSuccessResultNull() {
        ResponseMessage<T> message = new ResponseMessage<>();

        message.setStatus(RETURN_CODE_SUCCESS);
        message.setSuccess(RESPONSE_STATUS_TRUE);
        return new ResponseEntity<>(message, HttpStatus.OK);
    }
}