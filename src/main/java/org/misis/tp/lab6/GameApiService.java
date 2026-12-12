package org.misis.tp.lab6;

import org.misis.tp.lab3.game.GameFacade;
import org.misis.tp.lab3.hero.Hero;
import org.misis.tp.lab3.item.Item;
import org.misis.tp.lab3.location.ExpeditionReport;
import org.misis.tp.lab6.dto.GameRequests.CreateHeroRequest;
import org.misis.tp.lab6.dto.GameRequests.ExpeditionRequest;
import org.misis.tp.lab6.dto.GameRequests.InventoryRequest;
import org.misis.tp.lab6.dto.GameRequests.PurchaseRequest;
import org.misis.tp.lab6.dto.GameResponses.EquipmentChangeResponse;
import org.misis.tp.lab6.dto.GameResponses.ExpeditionResponse;
import org.misis.tp.lab6.dto.GameResponses.ExpeditionResultResponse;
import org.misis.tp.lab6.dto.GameResponses.HeroClassResponse;
import org.misis.tp.lab6.dto.GameResponses.HeroResponse;
import org.misis.tp.lab6.dto.GameResponses.ItemResponse;
import org.misis.tp.lab6.dto.GameResponses.LocationResponse;
import org.misis.tp.lab6.dto.GameResponses.TacticResponse;
import org.misis.tp.lab6.dto.GameResponses.TradeResponse;
import org.misis.tp.lab6.error.InventoryIndexException;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

@Service
public class GameApiService {

    private final GameFacade game;
    private final ApiMapper mapper;

    public GameApiService(GameFacade game) {
        this.game = game;
        mapper = new ApiMapper(game);
    }

    public synchronized List<HeroResponse> getHeroes() {
        return game.getHeroes().stream().map(mapper::toHeroResponse).toList();
    }

    public synchronized HeroResponse getHero(String name) {
        return mapper.toHeroResponse(game.getHero(name));
    }

    public synchronized HeroResponse createHero(CreateHeroRequest request) {
        return mapper.toHeroResponse(game.createHero(request.name(), request.heroClassCode()));
    }

    public synchronized List<HeroClassResponse> getHeroClasses() {
        return Arrays.stream(game.getHeroClasses()).map(mapper::toHeroClassResponse).toList();
    }

    public synchronized List<LocationResponse> getLocations() {
        return game.getLocations().stream().map(mapper::toLocationResponse).toList();
    }

    public synchronized List<TacticResponse> getTactics() {
        return game.getTactics().stream().map(mapper::toTacticResponse).toList();
    }

    public synchronized List<ItemResponse> getShop() {
        return game.getShowcase().stream().map(mapper::toItemResponse).toList();
    }

    public synchronized TradeResponse buy(String name, PurchaseRequest request) {
        Item item = game.buy(name, request.itemCode());
        return mapper.toTradeResponse(item, -item.getPrice(), mapper.toHeroResponse(game.getHero(name)));
    }

    public synchronized TradeResponse sell(String name, InventoryRequest request) {
        Hero hero = game.getHero(name);
        Item item = checkInventory(hero, request);
        int price = game.sell(name, request.inventoryIndex());
        return mapper.toTradeResponse(item, price, mapper.toHeroResponse(hero));
    }

    public synchronized EquipmentChangeResponse equip(String name, InventoryRequest request) {
        Hero hero = game.getHero(name);
        checkInventory(hero, request);
        Item item = game.equip(name, request.inventoryIndex());
        return mapper.toEquipmentChangeResponse(item, mapper.toHeroResponse(hero));
    }

    public synchronized ExpeditionResultResponse explore(String name, ExpeditionRequest request) {
        ExpeditionReport report = game.explore(name, request.locationCode(), request.tacticCode());
        return mapper.toExpeditionResultResponse(report, mapper.toHeroResponse(game.getHero(name)));
    }

    public synchronized List<ExpeditionResponse> getJournal(String name) {
        game.getHero(name);
        return game.getJournal(name).stream().map(mapper::toExpeditionResponse).toList();
    }

    private Item checkInventory(Hero hero, InventoryRequest request) {
        int index = request.inventoryIndex();
        if (index < 0 || index >= hero.getInventory().size()) {
            throw new InventoryIndexException();
        }
        return hero.getInventory().get(index);
    }

}
