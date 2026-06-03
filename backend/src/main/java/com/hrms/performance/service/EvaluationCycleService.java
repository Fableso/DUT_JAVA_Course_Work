package com.hrms.performance.service;

import com.hrms.performance.domain.model.CycleStatus;
import com.hrms.performance.domain.model.EvaluationCycle;
import com.hrms.performance.exception.CycleAlreadyActiveException;
import com.hrms.performance.exception.CycleNotFoundException;
import com.hrms.performance.repository.EvaluationCycleRepository;
import com.hrms.performance.service.dto.CreateCycleRequest;
import com.hrms.performance.service.dto.CycleResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
public class EvaluationCycleService {

    private final EvaluationCycleRepository cycleRepository;

    public CycleResponse createCycle(CreateCycleRequest request) {
        if (cycleRepository.existsByTypeAndStatus(request.type(), CycleStatus.ACTIVE)) {
            throw new CycleAlreadyActiveException(request.type());
        }
        EvaluationCycle cycle = EvaluationCycle.builder()
                .name(request.name())
                .type(request.type())
                .startDate(request.startDate())
                .endDate(request.endDate())
                .build();
        return toResponse(cycleRepository.save(cycle));
    }

    @Transactional(readOnly = true)
    public List<CycleResponse> listCycles() {
        return cycleRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(this::toResponse)
                .toList();
    }

    public CycleResponse completeCycle(UUID id) {
        EvaluationCycle cycle = cycleRepository.findById(id)
                .orElseThrow(() -> new CycleNotFoundException(id));
        cycle.setStatus(CycleStatus.COMPLETED);
        return toResponse(cycleRepository.save(cycle));
    }

    private CycleResponse toResponse(EvaluationCycle c) {
        return new CycleResponse(c.getId(), c.getName(), c.getType(),
                c.getStartDate(), c.getEndDate(), c.getStatus(), c.getCreatedAt());
    }
}
