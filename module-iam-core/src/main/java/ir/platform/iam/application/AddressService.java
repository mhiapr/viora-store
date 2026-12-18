package ir.platform.iam.application;

import ir.platform.iam.contracts.dto.AddressResponse;
import ir.platform.iam.contracts.dto.CreateAddressRequest;
import ir.platform.iam.domain.model.Address;
import ir.platform.iam.infrastructure.persistence.AddressJpaRepository;
import ir.platform.shared.kernel.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class AddressService {

    private final AddressJpaRepository addresses;

    public AddressService(AddressJpaRepository addresses) {
        this.addresses = addresses;
    }

    @Transactional(readOnly = true)
    public List<AddressResponse> list(UUID userId) {
        return addresses.findByUserIdOrderByDefaultAddressDescCreatedAtDesc(userId).stream()
                .map(IamMapper::toResponse)
                .toList();
    }

    @Transactional
    public AddressResponse create(UUID userId, CreateAddressRequest request) {
        if (request.defaultAddress()) {
            clearDefault(userId);
        }
        Address address = new Address();
        address.setUserId(userId);
        address.setRecipientName(request.recipientName());
        address.setRecipientPhone(request.recipientPhone());
        address.setProvince(request.province());
        address.setCity(request.city());
        address.setPostalCode(request.postalCode());
        address.setFullAddress(request.fullAddress());
        address.setDefaultAddress(request.defaultAddress());
        addresses.save(address);
        return IamMapper.toResponse(address);
    }

    @Transactional
    public void delete(UUID userId, UUID addressId) {
        Address address = addresses.findByIdAndUserId(addressId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Address not found"));
        addresses.delete(address);
    }

    private void clearDefault(UUID userId) {
        addresses.findByUserIdOrderByDefaultAddressDescCreatedAtDesc(userId).stream()
                .filter(Address::isDefaultAddress)
                .forEach(address -> {
                    address.setDefaultAddress(false);
                    addresses.save(address);
                });
    }
}
