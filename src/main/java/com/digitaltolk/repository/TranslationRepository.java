package com.digitaltolk.repository;

import com.digitaltolk.entity.Translation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TranslationRepository extends JpaRepository<Translation, Long> {

    @Query("SELECT t FROM Translation t WHERE t.key = :key AND t.locale.code = :localeCode")
    Optional<Translation> findByKeyAndLocaleCode(@Param("key") String key, @Param("localeCode") String localeCode);

    @Query("SELECT DISTINCT t FROM Translation t WHERE t.locale.code = :localeCode")
    List<Translation> findAllByLocaleCode(@Param("localeCode") String localeCode);

    @Query("SELECT DISTINCT t FROM Translation t " +
           "JOIN t.tags tag WHERE tag.name IN :tagNames")
    Page<Translation> findByTagNames(@Param("tagNames") List<String> tagNames, Pageable pageable);

    @Query("SELECT DISTINCT t FROM Translation t WHERE " +
           "LOWER(t.key) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(t.content) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    Page<Translation> searchByKeyOrContent(@Param("searchTerm") String searchTerm, Pageable pageable);

    @Query("SELECT DISTINCT t FROM Translation t " +
           "JOIN t.tags tag WHERE " +
           "tag.name IN :tagNames AND " +
           "(LOWER(t.key) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(t.content) LIKE LOWER(CONCAT('%', :searchTerm, '%')))")
    Page<Translation> searchByTagsAndKeyOrContent(
            @Param("tagNames") List<String> tagNames,
            @Param("searchTerm") String searchTerm,
            Pageable pageable);

    @Query("SELECT t FROM Translation t WHERE t.locale.code = :localeCode " +
           "ORDER BY t.updatedAt DESC")
    List<Translation> findAllByLocaleCodeOrderByUpdatedAtDesc(@Param("localeCode") String localeCode);
}

