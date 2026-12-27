package uz.pdp.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegisterRequest {
    @NotBlank(message = "Ism kiritilishi shart")
    @Size(max = 50)
    private String firstname;

    @NotBlank(message = "Familiya kiritilishi shart")
    @Size(max = 50)
    private String lastname;

    @NotBlank(message = "Email kiritilishi shart")
    @Email(message = "Email formati noto'g'ri")
    @Size(max = 100)
    private String email;

    @NotBlank(message = "Telefon raqam kiritilishi shart")
    @Size(max = 20)
    private String phone;

    @Size(max = 500)
    private String avatarUrl;

    @NotBlank(message = "Parol kiritilishi shart")
    @Size(min = 6, message = "Parol kamida 6 ta belgidan iborat bo'lishi kerak")
    private String password;
}
