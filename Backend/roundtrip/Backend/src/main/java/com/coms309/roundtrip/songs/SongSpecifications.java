package com.coms309.roundtrip.songs;

import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class SongSpecifications {

    public static Specification<Songs> withFilters(String title, String album, String artist, String genre, Integer year, Integer month, Integer day, LocalDate releaseDate) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (title != null) {
                predicates.add(criteriaBuilder.like(criteriaBuilder.lower(root.get("title")), "%" + title.toLowerCase() + "%"));
            }
            if (album != null) {
                predicates.add(criteriaBuilder.like(criteriaBuilder.lower(root.join("albumId").get("title")), "%" + album.toLowerCase() + "%"));
            }
            if (artist != null) {
                predicates.add(criteriaBuilder.like(criteriaBuilder.lower(root.join("artistId").get("username")), "%" + artist.toLowerCase() + "%"));
            }
            if (genre != null) {
                predicates.add(criteriaBuilder.equal(root.get("genre"), genre));
            }
            if (year != null) {
                predicates.add(criteriaBuilder.equal(criteriaBuilder.function("YEAR", Integer.class, root.get("uploadDate")), year));
            }
            if (month != null) {
                predicates.add(criteriaBuilder.equal(criteriaBuilder.function("MONTH", Integer.class, root.get("uploadDate")), month));
            }
            if (day != null) {
                predicates.add(criteriaBuilder.equal(criteriaBuilder.function("DAY", Integer.class, root.get("uploadDate")), day));
            }
            if (releaseDate != null) {
                predicates.add(criteriaBuilder.equal(root.get("uploadDate"), releaseDate));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}
