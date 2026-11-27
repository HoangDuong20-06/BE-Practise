package vn.rikkei.cinemabox.customer;

public record CustomerResponse(
        Long id,
        String fullName,
        String email,
        String phone,
        String memberLevel
){
    public static CustomerResponse from(Customer c) {
        return new CustomerResponse(
                c.getId(),
                c.getFullName(),
                c.getEmail(),
                c.getPhone(),
                c.getMemberLevel()
        );
    }
}
