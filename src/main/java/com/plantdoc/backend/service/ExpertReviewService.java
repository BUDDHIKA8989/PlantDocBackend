package com.plantdoc.backend.service;

import com.plantdoc.backend.model.ExpertReview;
import com.plantdoc.backend.repository.ExpertReviewRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class ExpertReviewService {

    @Autowired
    private ExpertReviewRepository expertReviewRepository;

    public List<ExpertReview> getPendingReviews() {
        return expertReviewRepository.findByStatusOrderByCreatedAtAsc("PENDING");
    }

    public List<ExpertReview> getReviewsByExpert(String expertId) {
        return expertReviewRepository.findByExpertId(expertId);
    }

    public ExpertReview createReview(ExpertReview review) {
        return expertReviewRepository.save(review);
    }

    public List<ExpertReview> getReviewsByFarmer(String farmerId) {
        return expertReviewRepository.findByFarmerId(farmerId);
    }

    public List<ExpertReview> getCompletedReviews() {
        return expertReviewRepository.findByStatus("COMPLETED");
    }

    public ExpertReview completeReview(String reviewId, ExpertReview.ExpertVerification verification, ExpertReview.Feedback feedback) {
        Optional<ExpertReview> reviewOpt = expertReviewRepository.findById(reviewId);
        if (reviewOpt.isPresent()) {
            ExpertReview review = reviewOpt.get();
            review.setExpertVerification(verification);
            review.setFeedback(feedback);
            review.setStatus("COMPLETED");
            review.setCompletedAt(LocalDateTime.now());
            return expertReviewRepository.save(review);
        }
        return null;
    }
}