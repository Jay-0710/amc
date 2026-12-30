package in.amcreminder.controller;

import in.amcreminder.enums.MasterDataType;
import in.amcreminder.model.request.CreateServiceMasterDataRequest;
import in.amcreminder.model.response.ServiceMasterDataDto;
import in.amcreminder.service.ServiceMasterDataService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping({"/v1/service-master", "/v1/service-master-data"})
@RequiredArgsConstructor
public class ServiceMasterDataControllerV1 {

    private final ServiceMasterDataService masterDataService;

    @PostMapping
    public ResponseEntity<ServiceMasterDataDto> createMasterData(@Valid @RequestBody CreateServiceMasterDataRequest request) {
        ServiceMasterDataDto dto = masterDataService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(dto);
    }

    @GetMapping
    public ResponseEntity<List<ServiceMasterDataDto>> listMasterData(@RequestParam(required = false) MasterDataType type) {
        if (type != null) {
            return ResponseEntity.ok(masterDataService.listByType(type));
        }
        return ResponseEntity.ok(masterDataService.listAll());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMasterData(@PathVariable String id) {
        masterDataService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
