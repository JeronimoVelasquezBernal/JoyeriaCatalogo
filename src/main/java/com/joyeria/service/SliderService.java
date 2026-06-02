package com.joyeria.service;

import com.joyeria.model.SliderImagen;
import com.joyeria.repository.SliderImagenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class SliderService {

    private final SliderImagenRepository sliderRepository;

    public List<SliderImagen> listarActivos() {
        return sliderRepository.findByActivoTrueOrderByOrdenAsc();
    }

    public List<SliderImagen> listarTodos() {
        return sliderRepository.findAll();
    }

    public Optional<SliderImagen> buscarPorId(Long id) {
        return sliderRepository.findById(id);
    }

    public SliderImagen guardar(SliderImagen slider) {
        return sliderRepository.save(slider);
    }

    public void eliminar(Long id) {
        sliderRepository.deleteById(id);
    }
}
