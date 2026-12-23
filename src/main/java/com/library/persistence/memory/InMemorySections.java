package com.library.persistence.memory;

import com.library.domain.item.Section;
import com.library.service.repository.SectionRepository;

public class InMemorySections extends InMemoryRepository<Section> implements SectionRepository {
}
