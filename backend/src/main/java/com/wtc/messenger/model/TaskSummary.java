package com.wtc.messenger.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
public class TaskSummary {
    private String title;
    private String priority;
    private LocalDateTime dueDate;
}
