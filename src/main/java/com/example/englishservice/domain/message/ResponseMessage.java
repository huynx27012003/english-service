package com.example.englishservice.domain.message;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Setter
@EqualsAndHashCode(callSuper = true)
public class ResponseMessage<T> extends BaseMessage {
    private T data;
}
