package com.connect.hub.helpers;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Builder 
@Getter 
@Setter 
@NoArgsConstructor 
@AllArgsConstructor 

public class Message {
    private String content;
    @Builder.Default
    private String title = "Info";
    @Builder.Default
    private MessageEnum type = MessageEnum.blue;
}
