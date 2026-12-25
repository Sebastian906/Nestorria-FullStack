package com.nestorria.server.modules.agency;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.nestorria.server.common.exception.ConflictException;
import com.nestorria.server.common.exception.ResourceNotFoundException;
import com.nestorria.server.modules.agency.dto.AgencyRegistrationRequest;
import com.nestorria.server.modules.agency.dto.AgencyResponse;
import com.nestorria.server.modules.user.User;
import com.nestorria.server.modules.user.UserRepository;
import com.nestorria.server.modules.user.UserRole;

@Service
public class AgencyService {
    private final AgencyRepository agencyRepository;
    private final UserRepository userRepository;

    public AgencyService(AgencyRepository agencyRepository, UserRepository userRepository) {
        this.agencyRepository = agencyRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public AgencyResponse register(String userId, AgencyRegistrationRequest request) {
        if (agencyRepository.existsByOwnerId(userId)) {
            throw new ConflictException("agency.already-exists");
        }

        User owner = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("not-found"));

        Agency agency = new Agency(
            request.name(),
            request.address(),
            request.contact(),
            request.email(),
            request.city(),
            owner
        );

        // Un ADMINISTRATOR puede registrar su agencia sin perder el rol global.
        if (owner.getRole() != UserRole.ADMINISTRATOR) {
            owner.setRole(UserRole.AGENCY_OWNER);
            userRepository.save(owner);
        }

        try {
            Agency saved = agencyRepository.saveAndFlush(agency);
            return AgencyResponse.fromEntity(saved);
        } catch (org.springframework.dao.DataIntegrityViolationException e) {
            throw new ConflictException("agency.already-exists");
        }
    }

    @Transactional(readOnly = true)
    public AgencyResponse getMyAgency(String userId) {
        Agency agency = agencyRepository.findByOwnerId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("not-found"));
        return AgencyResponse.fromEntity(agency);
    }

    @Transactional(readOnly = true)
    public List<AgencyResponse> getAllAgencies() {
        return agencyRepository.findAll()
            .stream()
            .map(AgencyResponse::fromEntity)
            .toList();
    }
}
