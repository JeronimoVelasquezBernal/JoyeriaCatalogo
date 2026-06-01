package com.joyeria.service;

import com.joyeria.model.Pago;
import com.joyeria.model.Pedido;
import com.joyeria.repository.PagoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PagoService {

    private final PagoRepository pagoRepository;

    public Pago simularPago(Pedido pedido, String nombreTitular,
                            String ultimosCuatroDigitos) {
        Pago pago = Pago.builder()
                .pedido(pedido)
                .nombreTitular(nombreTitular)
                .ultimosCuatroDigitos(ultimosCuatroDigitos)
                .estado("SIMULADO")
                .build();
        return pagoRepository.save(pago);
    }
}