package in.amcreminder.service;

import in.amcreminder.enums.MasterDataType;
import in.amcreminder.lib.exception.model.AmcException;
import in.amcreminder.model.entity.ServiceMasterData;
import in.amcreminder.model.entity.User;
import in.amcreminder.model.request.CreateServiceMasterDataRequest;
import in.amcreminder.model.response.ServiceMasterDataDto;
import in.amcreminder.repository.ServiceMasterDataDao;
import in.amcreminder.util.UserInfoFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ServiceMasterDataService {

    private final ServiceMasterDataDao masterDataDao;
    private final IAmcRequestContextFacade contextFacade;

    public ServiceMasterDataDto create(CreateServiceMasterDataRequest request) {
        String companyId = contextFacade.getCompanyId();
        User user = contextFacade.getUser();

        ServiceMasterData existing = masterDataDao.findByNameAndType(request.getName().trim(), request.getType(), companyId);
        if (existing != null) {
            throw AmcException.conflict("Master data already exists for type " + request.getType() + " with name: " + request.getName());
        }

        ServiceMasterData data = ServiceMasterData.builder()
                .companyId(companyId)
                .type(request.getType())
                .name(request.getName().trim())
                .parentCategory(request.getParentCategory())
                .description(request.getDescription())
                .standardCharge(request.getStandardCharge() != null ? request.getStandardCharge() : BigDecimal.ZERO)
                .active(true)
                .build();

        data = masterDataDao.insert(data, UserInfoFactory.create(user));
        return mapToDto(data);
    }

    public List<ServiceMasterDataDto> listByType(MasterDataType type) {
        String companyId = contextFacade.getCompanyId();
        return masterDataDao.findByType(type, companyId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public List<ServiceMasterDataDto> listAll() {
        String companyId = contextFacade.getCompanyId();
        return masterDataDao.findAllForCompany(companyId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public void delete(String id) {
        String companyId = contextFacade.getCompanyId();
        User user = contextFacade.getUser();
        ServiceMasterData data = masterDataDao.findByIdForCompany(id, companyId);
        if (data == null) {
            throw AmcException.notFound("Master data not found: " + id);
        }
        data.setActive(false);
        masterDataDao.update(data, UserInfoFactory.create(user));
    }

    private ServiceMasterDataDto mapToDto(ServiceMasterData data) {
        return ServiceMasterDataDto.builder()
                .id(data.get_id())
                .companyId(data.getCompanyId())
                .type(data.getType())
                .name(data.getName())
                .parentCategory(data.getParentCategory())
                .description(data.getDescription())
                .standardCharge(data.getStandardCharge())
                .active(data.isActive())
                .createdAt(data.getCreatedAt())
                .build();
    }
}
