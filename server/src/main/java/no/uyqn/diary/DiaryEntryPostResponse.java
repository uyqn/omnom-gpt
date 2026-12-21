package no.uyqn.diary;

import java.time.Instant;
import java.time.LocalDate;

record DiaryEntryPostResponse(
        long id,
        String name,
        Meal meal,
        EntrySource source,
        Double weight,
        Double kcal,
        Double protein,
        Double carbohydrate,
        Double fat,
        LocalDate date,
        Instant createdAt) {}
