package com.wafferha.DTO.Out;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CardTypeOutDTO {
    private Integer id;
    private String name;
    private String category;
    private Double cashbackRatePct;
    private String description;
}
