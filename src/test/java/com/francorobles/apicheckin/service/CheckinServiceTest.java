package com.francorobles.apicheckin.service;

import com.francorobles.apicheckin.dto.CheckInResponseDTO;
import com.francorobles.apicheckin.entity.CheckInEntity;
import com.francorobles.apicheckin.exception.CheckInNotFoundException;
import com.francorobles.apicheckin.repository.ICheckinRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CheckinServiceTest {

    @Mock
    private ICheckinRepository checkinRepository;

    @InjectMocks
    private CheckinService checkinService;

    @Test
    void alternarCargado_debeCambiarDeFalseATrueYGuardar() {
        CheckInEntity entidad = new CheckInEntity();
        entidad.setNombre("Franco");
        entidad.setApellido("Robles");
        entidad.setCargado(false);

        when(checkinRepository.findById(1L)).thenReturn(Optional.of(entidad));
        when(checkinRepository.save(any(CheckInEntity.class))).thenAnswer(inv -> inv.getArgument(0));

        CheckInResponseDTO resultado = checkinService.updateStatus(1L);

        assertTrue(resultado.cargado());
        verify(checkinRepository).save(entidad);
    }

    @Test
    void alternarCargado_debeLanzarExcepcionSiNoExisteId() {
        when(checkinRepository.findById(9999L)).thenReturn(Optional.empty());

        assertThrows(CheckInNotFoundException.class, () -> checkinService.updateStatus(9999L));
        verify(checkinRepository, never()).save(any());
    }

    @Test
    void eliminar_debeBorrarCuandoExisteId() {
        when(checkinRepository.existsById(1L)).thenReturn(true);

        checkinService.eliminar(1L);

        verify(checkinRepository).deleteById(1L);
    }

    @Test
    void eliminar_debeLanzarExcepcionSiNoExisteId() {
        when(checkinRepository.existsById(9999L)).thenReturn(false);

        assertThrows(CheckInNotFoundException.class, () -> checkinService.eliminar(9999L));
        verify(checkinRepository, never()).deleteById(any());
    }
}