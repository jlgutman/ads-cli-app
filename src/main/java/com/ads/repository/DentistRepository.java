package com.ads.repository;

import com.ads.domain.Dentist;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class DentistRepository {

    private static final DentistRepository INSTANCE = new DentistRepository();

    private DentistRepository() {}

    public static DentistRepository getInstance() {
        return INSTANCE;
    }

    public List<Dentist> findAll() {
        return Collections.unmodifiableList(DataStore.getInstance().getDentists());
    }

    public Optional<Dentist> findById(int id) {
        return DataStore.getInstance().getDentists().stream()
                .filter(d -> d.getDentistId() == id)
                .findFirst();
    }
}
