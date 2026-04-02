package com.riftretail.item.web;

import com.riftretail.item.dto.ItemDTO;
import com.riftretail.item.service.CatalogService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/items")
public class ItemController {

    private final CatalogService catalogService;

    public ItemController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @GetMapping
    public List<ItemDTO> list() {
        return catalogService.listAll();
    }

    @GetMapping("/{id}")
    public ItemDTO get(@PathVariable long id) {
        return catalogService.getById(id);
    }
}
