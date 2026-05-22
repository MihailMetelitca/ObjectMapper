package dto;

/**
 * DTO for {@link entity.Customer}
 */
public record CustomerResponse( Long id,
                                String firstName,
                                String lastName,
                                String email,
                                String contactNumber) {
}