package ir.platform.bootstrap.temp;

import ir.platform.shared.kernel.validation.ValidCurrencyCode;
import ir.platform.shared.kernel.validation.ValidPhoneNumber;

public class SmokeCustomValidationRequest {

    @ValidPhoneNumber
    private String phoneNumber;

    @ValidCurrencyCode
    private String currencyCode;

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getCurrencyCode() {
        return currencyCode;
    }

    public void setCurrencyCode(String currencyCode) {
        this.currencyCode = currencyCode;
    }
}
