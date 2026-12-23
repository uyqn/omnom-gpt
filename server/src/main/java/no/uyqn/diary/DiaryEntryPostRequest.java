package no.uyqn.diary;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.OptBoolean;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

record DiaryEntryPostRequest(
        @NotBlank @Size(max = 255) String name,
        @NotNull Meal meal,
        @Positive @DecimalMax("10000") Double weight,
        @PositiveOrZero @DecimalMax("100000") Double kcal,
        @PositiveOrZero @DecimalMax("10000") Double protein,
        @PositiveOrZero @DecimalMax("10000") Double carbohydrate,
        @PositiveOrZero @DecimalMax("10000") Double fat,
        @NotNull @JsonFormat(lenient = OptBoolean.FALSE) LocalDate date) {}
