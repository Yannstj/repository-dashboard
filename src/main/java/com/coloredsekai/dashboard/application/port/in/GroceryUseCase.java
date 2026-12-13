package com.coloredsekai.dashboard.application.port.in;

import java.util.List;
import java.util.UUID;

import com.coloredsekai.dashboard.domain.GroceryCategory;
import com.coloredsekai.dashboard.domain.GroceryItem;

public interface GroceryUseCase {

    List<GroceryItem> list();

    // Ajouté en fin de liste, non coché
    UUID create(GroceryCategory category, String label);

    // La catégorie d'un article ne change pas : on le supprime et on en crée un autre
    void update(UUID id, String label, boolean done);

    void delete(UUID id);
}
