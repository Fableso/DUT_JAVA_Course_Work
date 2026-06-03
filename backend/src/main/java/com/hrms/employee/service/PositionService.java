package com.hrms.employee.service;

import com.hrms.employee.domain.model.Position;
import com.hrms.employee.exception.PositionHasEmployeesException;
import com.hrms.employee.exception.PositionNotFoundException;
import com.hrms.employee.exception.PositionTitleAlreadyExistsException;
import com.hrms.employee.repository.PositionRepository;
import com.hrms.employee.service.dto.PositionRequest;
import com.hrms.employee.service.dto.PositionResponse;
import com.hrms.employee.service.mapper.PositionMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
public class PositionService {

    private final PositionRepository positionRepository;
    private final PositionMapper positionMapper;
    private final com.hrms.employee.repository.EmployeeRepository employeeRepository;

    @Transactional(readOnly = true)
    public List<PositionResponse> findAll() {
        return positionRepository.findAll()
                .stream()
                .map(positionMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public PositionResponse findById(UUID id) {
        return positionMapper.toResponse(
                positionRepository.findById(id)
                        .orElseThrow(() -> new PositionNotFoundException(id))
        );
    }

    public PositionResponse create(PositionRequest request) {
        if (positionRepository.existsByTitleIgnoreCase(request.getTitle())) {
            throw new PositionTitleAlreadyExistsException(request.getTitle());
        }
        return positionMapper.toResponse(positionRepository.save(positionMapper.toEntity(request)));
    }

    public PositionResponse update(UUID id, PositionRequest request) {
        Position position = positionRepository.findById(id)
                .orElseThrow(() -> new PositionNotFoundException(id));

        if (!position.getTitle().equalsIgnoreCase(request.getTitle())
                && positionRepository.existsByTitleIgnoreCase(request.getTitle())) {
            throw new PositionTitleAlreadyExistsException(request.getTitle());
        }

        positionMapper.updateEntity(request, position);
        return positionMapper.toResponse(positionRepository.save(position));
    }

    public void delete(UUID id) {
        Position position = positionRepository.findById(id)
                .orElseThrow(() -> new PositionNotFoundException(id));

        int employeeCount = employeeRepository.countByPositionIdAndActiveTrue(id);
        if (employeeCount > 0) {
            throw new PositionHasEmployeesException(position.getTitle());
        }

        positionRepository.delete(position);
    }
}
