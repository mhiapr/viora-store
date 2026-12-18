package ir.platform.iam.application;

import ir.platform.iam.contracts.dto.AddressResponse;
import ir.platform.iam.contracts.dto.UserSummary;
import ir.platform.iam.domain.model.Address;
import ir.platform.iam.domain.model.Role;
import ir.platform.iam.domain.model.User;

import java.util.Set;
import java.util.stream.Collectors;

public final class IamMapper {

    private IamMapper() {
    }

    public static UserSummary toSummary(User user) {
        Set<String> roles = user.getRoles().stream()
                .map(Role::getCode)
                .collect(Collectors.toSet());
        return new UserSummary(
                user.getId(),
                user.getPhoneNumber(),
                user.getEmail(),
                user.getDisplayName(),
                user.getAvatarUrl(),
                user.getUserType().name(),
                user.getStatus().name(),
                roles);
    }

    public static AddressResponse toResponse(Address address) {
        return new AddressResponse(
                address.getId(),
                address.getRecipientName(),
                address.getRecipientPhone(),
                address.getProvince(),
                address.getCity(),
                address.getPostalCode(),
                address.getFullAddress(),
                address.isDefaultAddress());
    }
}
