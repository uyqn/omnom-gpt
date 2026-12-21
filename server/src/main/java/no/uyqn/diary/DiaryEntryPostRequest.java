package no.uyqn.diary;

import java.time.LocalDate;

record DiaryEntryPostRequest(
        String name,
        Meal meal,
        Double weight,
        Double kcal,
        Double protein,
        Double carbohydrate,
        Double fat,
        LocalDate date) {}
