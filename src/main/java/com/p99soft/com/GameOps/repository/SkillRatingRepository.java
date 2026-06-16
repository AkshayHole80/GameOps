package com.p99soft.com.GameOps.repository;

import com.p99soft.com.GameOps.model.SkillRating;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SkillRatingRepository extends JpaRepository<SkillRating, String> {
}
