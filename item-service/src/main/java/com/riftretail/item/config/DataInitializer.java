package com.riftretail.item.config;

import com.riftretail.item.domain.Item;
import com.riftretail.item.repo.ItemRepository;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final ItemRepository itemRepository;

    public DataInitializer(ItemRepository itemRepository) {
        this.itemRepository = itemRepository;
    }

    @Override
    public void run(String... args) {
        if (itemRepository.count() > 0) {
            log.info("Rift Catalog already seeded — no respawn needed.");
            return;
        }
        List<Item> iconic = List.of(
                item("Infinity Edge", 3400, "+55 Attack Damage, +25% Critical Rate", "Attack"),
                item("Guardian Angel", 2800, "+45 Attack Damage, +40 Armor", "Defense"),
                item("Luden's Echo", 2800, "+85 Ability Power, +300 Mana", "Magic"),
                item("Sunfire Aegis", 2800, "+400 Health, +35 Armor", "Defense"),
                item("Zhonya's Hourglass", 2800, "+100 Ability Power, +45 Armor", "Magic"));
        itemRepository.saveAll(iconic);
        log.info("Seeded {} iconic Wild Rift items — The Shopkeeper approves!", iconic.size());
    }

    private static Item item(String name, int gold, String stats, String category) {
        Item i = new Item();
        i.setName(name);
        i.setGoldCost(gold);
        i.setStats(stats);
        i.setCategory(category);
        return i;
    }
}
