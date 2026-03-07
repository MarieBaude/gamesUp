package com.gamesUP.dto.response;

import com.gamesUP.model.Publisher;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PublisherResponse {
    private Long id;
    private String name;
    private String contactInfo;

    public static PublisherResponse fromEntity(Publisher publisher) {
        if (publisher == null) {
            return null;
        }

        return PublisherResponse.builder()
                .id(publisher.getId())
                .name(publisher.getName())
                .contactInfo(publisher.getContactInfo())
                .build();
    }
}