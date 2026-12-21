package no.uyqn.diary;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
class DiaryEntryRepository implements PanacheRepositoryBase<DiaryEntry, Long> {}
