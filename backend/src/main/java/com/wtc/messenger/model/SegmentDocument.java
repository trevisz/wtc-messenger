package com.wtc.messenger.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "segments")
public class SegmentDocument {
    @Id
    private String id;
    private String name;        // ex: "Clientes Premium", "Inadimplentes"
    private String description;
}