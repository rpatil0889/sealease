package com.sealease.user.util;

import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class SequenceUtils {

    private final EntityManager entityManager;


//    public String getNextSequenceNumber(String sequenceName, String prefix, int length) {
//        Query nextValQuery = entityManager.createNativeQuery("SELECT nextval(:seqName)");
//        nextValQuery.setParameter("seqName", sequenceName);
//
//        Long nextVal = ((Number) nextValQuery.getSingleResult()).longValue();
//
//        return prefix + String.format("%0" + length + "d", nextVal);
//    }

    @Transactional
    public String getNextSequenceNumber(String sequenceName, String prefix, int length) {

        // Lock the row to prevent race conditions
        Query query = entityManager.createNativeQuery(
                "SELECT next_val FROM sequence_generator WHERE name = :seqName FOR UPDATE");
        query.setParameter("seqName", sequenceName);

        Long nextVal;
        try {
            nextVal = ((Number) query.getSingleResult()).longValue();
        } catch (Exception e) {
            // If sequence row doesn't exist, insert initial value 1
            nextVal = 1L;
            entityManager.createNativeQuery(
                            "INSERT INTO sequence_generator (name, next_val) VALUES (:seqName, :nextVal)")
                    .setParameter("seqName", sequenceName)
                    .setParameter("nextVal", nextVal + 1)
                    .executeUpdate();

            return prefix + String.format("%0" + length + "d", nextVal);
        }

        // Update next value
        entityManager.createNativeQuery(
                        "UPDATE sequence_generator SET next_val = next_val + 1 WHERE name = :seqName")
                .setParameter("seqName", sequenceName)
                .executeUpdate();

        return prefix + String.format("%0" + length + "d", nextVal);
    }
}
