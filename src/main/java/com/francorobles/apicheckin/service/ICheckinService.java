package com.francorobles.apicheckin.service;

import com.francorobles.apicheckin.dto.CheckInResponseDTO;
import com.francorobles.apicheckin.dto.CheckinEntityDTO;
import com.francorobles.apicheckin.entity.CheckInEntity;
import org.springframework.http.ResponseEntity;

import java.util.List;

public interface ICheckinService {
    List<CheckInResponseDTO> getAllCheckin();
    public CheckInResponseDTO save(CheckinEntityDTO checkinDTO);
    public List<CheckInResponseDTO> getAllCheckinOrderByDate();
    public CheckInResponseDTO actualizar(Long id, CheckinEntityDTO dto);
    public CheckInResponseDTO updateStatus(Long id);
    public void eliminar(Long id);
    List<CheckInResponseDTO> getCheckinsByEstado(boolean cargado);
}
