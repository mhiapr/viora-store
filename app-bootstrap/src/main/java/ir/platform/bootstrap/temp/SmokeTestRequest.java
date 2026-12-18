package ir.platform.bootstrap.temp;

import jakarta.validation.constraints.NotBlank;

public class SmokeTestRequest {

    @NotBlank
    private String name;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
