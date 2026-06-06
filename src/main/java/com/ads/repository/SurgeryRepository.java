package com.ads.repository;

import com.ads.domain.Surgery;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class SurgeryRepository {

    private static final SurgeryRepository INSTANCE = new SurgeryRepository();

    private SurgeryRepository() {}

    public static SurgeryRepository getInstance() {
        return INSTANCE;
    }

    public List<Surgery> findAll() {
        return Collections.unmodifiableList(DataStore.getInstance().getSurgeries());
    }

    public Optional<Surgery> findById(int id) {
        return DataStore.getInstance().getSurgeries().stream()
                .filter(s -> s.getSurgeryId() == id)
                .findFirst();
    }
}
