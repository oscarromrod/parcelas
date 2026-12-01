package com.daw.parcelas.services;

import com.daw.parcelas.repository.LecturaRepository;
import org.springframework.stereotype.Service;

@Service
public class LecturaServiceImpl implements LecturaService {

    private final LecturaRepository lecturaRepository;

    public LecturaServiceImpl(LecturaRepository lecturaRepository) {
        this.lecturaRepository = lecturaRepository;
    }

    @Override
    public long contarLecturas() {
        return lecturaRepository.count();
    }
}
