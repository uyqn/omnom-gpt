package no.uyqn.diary;

import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import no.uyqn.user.UserService;
import org.jboss.resteasy.reactive.ResponseStatus;
import org.jboss.resteasy.reactive.RestResponse;

@Path("diary/entries")
class DiaryEntryResource {
    private final UserService userService;
    private final DiaryEntryRepository repository;

    DiaryEntryResource(UserService userService, DiaryEntryRepository repository) {
        this.userService = userService;
        this.repository = repository;
    }

    @POST
    @Transactional
    @Produces(MediaType.APPLICATION_JSON)
    @ResponseStatus(RestResponse.StatusCode.CREATED)
    public DiaryEntryPostResponse post(@Valid @NotNull DiaryEntryPostRequest request) {
        var diaryEntry = new DiaryEntry(userService.currentUser().id());
        diaryEntry.setName(request.name());
        diaryEntry.setMeal(request.meal());
        diaryEntry.setSource(EntrySource.MANUAL);
        diaryEntry.setWeight(request.weight());
        diaryEntry.setKcal(request.kcal());
        diaryEntry.setProtein(request.protein());
        diaryEntry.setCarbohydrate(request.carbohydrate());
        diaryEntry.setFat(request.fat());
        diaryEntry.setDate(request.date());

        repository.persist(diaryEntry);

        return new DiaryEntryPostResponse(
                diaryEntry.getId(),
                diaryEntry.getName(),
                diaryEntry.getMeal(),
                diaryEntry.getSource(),
                diaryEntry.getWeight(),
                diaryEntry.getKcal(),
                diaryEntry.getProtein(),
                diaryEntry.getCarbohydrate(),
                diaryEntry.getFat(),
                diaryEntry.getDate(),
                diaryEntry.getCreatedAt());
    }
}
