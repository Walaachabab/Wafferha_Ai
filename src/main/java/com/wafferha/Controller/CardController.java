package com.wafferha.Controller;

import com.wafferha.Api.ApiResponse;
import com.wafferha.Service.CardRecommendationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;










@RestController
@RequestMapping("/api/v1/cards")
@RequiredArgsConstructor
public class CardController {

    private final CardRecommendationService cardRecommendationService;

    @GetMapping("/get")
    public ResponseEntity<?> getAll() {
        return ResponseEntity.ok(cardRecommendationService.getAllCards());
    }

    @PostMapping("/recommend/{userId}")
    public ResponseEntity<?> recommend(@PathVariable Integer userId) {
        return ResponseEntity.ok(
                ApiResponse.flat("AI cashback-card recommendation", cardRecommendationService.recommend(userId)));
    }
}
