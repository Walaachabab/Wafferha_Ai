package com.wafferha.DTO.Out;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CardSavingOutDTO {
    private String cardName;
    private String category;
    private Double cashbackRatePct;
    private Double categorySpend;
    private Double wouldHaveSaved;
}
