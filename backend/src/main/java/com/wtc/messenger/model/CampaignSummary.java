package com.wtc.messenger.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
public class CampaignSummary {
    private String title;
    private String status;
    private LocalDateTime sentAt;
}
