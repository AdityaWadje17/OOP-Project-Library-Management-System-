package com.library.persistence.memory;

import com.library.domain.item.LibraryItem;
import com.library.service.repository.ItemRepository;

public class InMemoryItems extends InMemoryRepository<LibraryItem> implements ItemRepository {
}
