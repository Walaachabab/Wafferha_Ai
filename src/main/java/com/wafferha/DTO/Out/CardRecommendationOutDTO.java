package com.wafferha.DTO.Out;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CardRecommendationOutDTO {
    private Integer userId;
    private String recommendedCard;
    private String category;
    private Double cashbackRatePct;
    private Double categorySpend;
    private Double wouldHaveSaved;
    private String message;
    private String modelVersion;
    private List<CardSavingOutDTO> options;
}
