package com.francorobles.apicheckin.service;

import com.francorobles.apicheckin.dto.CheckInResponseDTO;
import com.francorobles.apicheckin.dto.CheckinEntityDTO;
import com.francorobles.apicheckin.entity.CheckInEntity;
import com.francorobles.apicheckin.exception.CheckInNotFoundException;
import com.francorobles.apicheckin.repository.ICheckinRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class CheckinService implements ICheckinService{

    private final ICheckinRepository checkinRepository;

    public CheckinService(ICheckinRepository checkinRepository) {
        this.checkinRepository = checkinRepository;
    }

    @Override
    public List<CheckInResponseDTO> getAllCheckinOrderByDate() {
        return checkinRepository.findAllByOrderByFechaCreacionDesc()
                .stream()
                .map(CheckInResponseDTO::fromEntity)
                .toList();
    }

    @Override
    public List<CheckInResponseDTO> getAllCheckin() {
        return checkinRepository.findAll()
                .stream()
                .map(CheckInResponseDTO::fromEntity)
                .toList();
    }

    @Override
    public CheckInResponseDTO save(CheckinEntityDTO checkinDTO) {
        CheckInEntity guardado = checkinRepository.save(new CheckInEntity(checkinDTO));
        return CheckInResponseDTO.fromEntity(guardado);
    }

    @Override
    public CheckInResponseDTO actualizar(Long id, CheckinEntityDTO dto) {
        CheckInEntity existente = checkinRepository.findById(id)
                .orElseThrow(() -> new CheckInNotFoundException(id));

        existente.setReserva(dto.getReserva());
        existente.setNombre(dto.getNombre());
        existente.setApellido(dto.getApellido());
        existente.setFechaDeNacimiento(dto.getFechaDeNacimiento());
        existente.setDni(dto.getDni());
        existente.setTelefono(dto.getTelefono());
        existente.setNacionalidad(dto.getNacionalidad());
        existente.setProvincia(dto.getProvincia());
        existente.setEmail(dto.getEmail());
        existente.setDireccion(dto.getDireccion());
        existente.setCodigo_postal(dto.getCodigo_postal());
        existente.setPatente(dto.getPatente());
        return CheckInResponseDTO.fromEntity(checkinRepository.save(existente));
    }

    @Override
    public void eliminar(Long id) {
        if (!checkinRepository.existsById(id)) {
            throw new CheckInNotFoundException(id);
        }
        checkinRepository.deleteById(id);
    }

    @Override
    public List<CheckInResponseDTO> getCheckinsByEstado(boolean cargado) {
        return checkinRepository.findByCargadoOrderByFechaCreacionDesc(cargado)
                .stream()
                .map(CheckInResponseDTO::fromEntity).toList();
    }

    @Override
    public CheckInResponseDTO updateStatus(Long id) {
        CheckInEntity existente = checkinRepository.findById(id)
                .orElseThrow(() -> new CheckInNotFoundException(id));

        existente.setCargado(!existente.isCargado());
        return CheckInResponseDTO.fromEntity(checkinRepository.save(existente));
    }

}
