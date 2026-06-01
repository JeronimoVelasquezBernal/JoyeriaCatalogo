package com.joyeria.service;

import com.joyeria.model.PedidoItem;
import com.joyeria.repository.PedidoItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FinanzasService {

    private final PedidoItemRepository pedidoItemRepository;

    public record ResumenFinanciero(
            double ingresos,
            double egresos,
            double ganancia,
            int unidadesVendidas
    ) {}

    public ResumenFinanciero calcular(LocalDateTime desde, LocalDateTime hasta) {
        List<PedidoItem> items = pedidoItemRepository.findByPeriodo(desde, hasta);

        double ingresos = items.stream()
                .mapToDouble(i -> i.getPrecioUnitario() * i.getCantidad())
                .sum();

        double egresos = items.stream()
                .mapToDouble(i -> i.getCostoUnitario() * i.getCantidad())
                .sum();

        int unidades = items.stream()
                .mapToInt(PedidoItem::getCantidad)
                .sum();

        return new ResumenFinanciero(ingresos, egresos, ingresos - egresos, unidades);
    }

    public ResumenFinanciero calcularHoy() {
        LocalDateTime inicio = LocalDate.now().atStartOfDay();
        LocalDateTime fin = inicio.plusDays(1).minusSeconds(1);
        return calcular(inicio, fin);
    }

    public ResumenFinanciero calcularEstaSemana() {
        LocalDateTime fin = LocalDateTime.now();
        LocalDateTime inicio = fin.minusDays(7);
        return calcular(inicio, fin);
    }

    public ResumenFinanciero calcularEsteMes() {
        LocalDateTime fin = LocalDateTime.now();
        LocalDateTime inicio = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        return calcular(inicio, fin);
    }

    public ResumenFinanciero calcularEsteAnio() {
        LocalDateTime fin = LocalDateTime.now();
        LocalDateTime inicio = LocalDate.now().withDayOfYear(1).atStartOfDay();
        return calcular(inicio, fin);
    }

    public ResumenFinanciero calcularTotal() {
        LocalDateTime inicio = LocalDateTime.of(2000, 1, 1, 0, 0);
        LocalDateTime fin = LocalDateTime.now();
        return calcular(inicio, fin);
    }
}
