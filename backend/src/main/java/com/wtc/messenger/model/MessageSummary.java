package com.wtc.messenger.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
public class MessageSummary {
    private String text;
    private boolean fromMe;
    private LocalDateTime timestamp;
}