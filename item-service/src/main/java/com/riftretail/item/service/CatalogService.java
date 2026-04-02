package com.riftretail.item.service;

import com.riftretail.item.domain.Item;
import com.riftretail.item.dto.ItemDTO;
import com.riftretail.item.repo.ItemRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CatalogService {

    private final ItemRepository itemRepository;

    public CatalogService(ItemRepository itemRepository) {
        this.itemRepository = itemRepository;
    }

    @Transactional(readOnly = true)
    public List<ItemDTO> listAll() {
        return itemRepository.findAll().stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public ItemDTO getById(long id) {
        return itemRepository
                .findById(id)
                .map(this::toDto)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Item not found in the Rift."));
    }

    private ItemDTO toDto(Item item) {
        return new ItemDTO(item.getId(), item.getName(), item.getGoldCost(), item.getStats(), item.getCategory());
    }
}
