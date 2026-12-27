package uz.pdp.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OrderRequest {
    @NotBlank(message = "Shahar nomini kiriting")
    @Size(max = 100)
    private String city;

    @NotBlank(message = "Ko'cha nomini kiriting")
    @Size(max = 150)
    private String street;

    @NotBlank(message = "Uy raqamini kiriting")
    @Size(max = 50)
    private String houseNumber;

    @Size(max = 255)
    private String additionalInfo;
}
